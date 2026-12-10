package DAO_layer;

import java.time.LocalDate;
import java.util.List;

import entity.Employee;
import entity.LeaveRequest;

public class LeaveRequestDao extends BaseDao {

	public void create(int employeeId, LocalDate start, LocalDate end, String reason) {
		run(s -> {
			LeaveRequest l = new LeaveRequest();
			l.setEmployee(s.getReference(Employee.class, employeeId));
			l.setStartDate(start);
			l.setEndDate(end);
			l.setReason(reason);
			l.setStatus("PENDING");
			l.setAppliedOn(LocalDate.now());
			s.persist(l);
		});
	}

	public LeaveRequest findById(int id) {
		return read(s -> s.createQuery(
				"select l from LeaveRequest l join fetch l.employee where l.id = :id", LeaveRequest.class)
				.setParameter("id", id).uniqueResult());
	}

	public List<LeaveRequest> findByEmployee(int employeeId) {
		return read(s -> s.createQuery(
				"from LeaveRequest l where l.employee.id = :e order by l.startDate desc", LeaveRequest.class)
				.setParameter("e", employeeId).list());
	}

	/** status null or empty = all */
	public List<LeaveRequest> findByStatus(String status) {
		return read(s -> {
			boolean filter = status != null && !status.isEmpty();
			String hql = "select l from LeaveRequest l join fetch l.employee e"
					+ (filter ? " where l.status = :st" : "") + " order by l.startDate desc";
			org.hibernate.query.Query<LeaveRequest> q = s.createQuery(hql, LeaveRequest.class);
			if (filter) {
				q.setParameter("st", status);
			}
			return q.list();
		});
	}

	public boolean hasOverlap(int employeeId, LocalDate start, LocalDate end) {
		return read(s -> s.createQuery(
				"select count(l) from LeaveRequest l where l.employee.id = :e and l.status <> 'REJECTED' "
						+ "and l.startDate <= :end and l.endDate >= :start", Long.class)
				.setParameter("e", employeeId).setParameter("start", start).setParameter("end", end)
				.uniqueResult() > 0);
	}

	public void decide(int id, String status, String reviewer) {
		run(s -> {
			LeaveRequest l = s.get(LeaveRequest.class, id);
			if (l != null && "PENDING".equals(l.getStatus())) {
				l.setStatus(status);
				l.setReviewedBy(reviewer);
			}
		});
	}

	public long countByStatus(String status) {
		return read(s -> s.createQuery("select count(l) from LeaveRequest l where l.status = :st", Long.class)
				.setParameter("st", status).uniqueResult());
	}
}
