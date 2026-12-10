package DAO_layer;

import java.util.List;

import org.hibernate.query.Query;

import entity.Employee;
import entity.Role;
import entity.User;

public class EmployeeDao extends BaseDao {

	/** saves the employee and (optionally) its login in ONE transaction */
	public void saveWithAccount(Employee employee, User user, String roleName) {
		run(s -> {
			s.persist(employee);
			if (user != null) {
				Role role = s.createQuery("from Role where name = :n", Role.class)
						.setParameter("n", roleName).uniqueResult();
				if (role == null) {
					throw new IllegalStateException("Role not found: " + roleName);
				}
				user.setEmployee(employee);
				user.getRoles().add(role);
				s.persist(user);
			}
		});
	}

	public Employee merge(Employee employee) {
		return tx(s -> (Employee) s.merge(employee));
	}

	/** department and address are loaded, so the result is safe to use after the session closes */
	public Employee findById(int id) {
		return read(s -> s.createQuery(
				"select e from Employee e left join fetch e.department left join fetch e.address "
						+ "where e.id = :id and e.deleted = false", Employee.class)
				.setParameter("id", id).uniqueResult());
	}

	public List<Employee> search(String q, Integer deptId, int page, int size) {
		return read(s -> {
			StringBuilder hql = new StringBuilder(
					"select e from Employee e left join fetch e.department where e.deleted = false");
			appendFilters(hql, q, deptId);
			hql.append(" order by e.id desc");
			Query<Employee> query = s.createQuery(hql.toString(), Employee.class);
			bind(query, q, deptId);
			query.setFirstResult((page - 1) * size);
			query.setMaxResults(size);
			return query.list();
		});
	}

	public long count(String q, Integer deptId) {
		return read(s -> {
			StringBuilder hql = new StringBuilder("select count(e) from Employee e where e.deleted = false");
			appendFilters(hql, q, deptId);
			Query<Long> query = s.createQuery(hql.toString(), Long.class);
			bind(query, q, deptId);
			return query.uniqueResult();
		});
	}

	private void appendFilters(StringBuilder hql, String q, Integer deptId) {
		if (q != null && !q.isEmpty()) {
			hql.append(" and (lower(e.firstname) like :q or lower(e.lastname) like :q"
					+ " or lower(e.email) like :q or e.phone like :q)");
		}
		if (deptId != null) {
			hql.append(" and e.department.id = :dept");
		}
	}

	private void bind(Query<?> query, String q, Integer deptId) {
		if (q != null && !q.isEmpty()) {
			query.setParameter("q", "%" + q.toLowerCase() + "%");
		}
		if (deptId != null) {
			query.setParameter("dept", deptId);
		}
	}

	public boolean existsByEmail(String email, int excludeId) {
		return read(s -> s.createQuery(
				"select count(e) from Employee e where lower(e.email) = :v and e.id <> :id", Long.class)
				.setParameter("v", email.toLowerCase()).setParameter("id", excludeId).uniqueResult() > 0);
	}

	public boolean existsByPhone(String phone, int excludeId) {
		return read(s -> s.createQuery(
				"select count(e) from Employee e where e.phone = :v and e.id <> :id", Long.class)
				.setParameter("v", phone).setParameter("id", excludeId).uniqueResult() > 0);
	}

	/** soft delete: the row stays for history, the person can no longer log in */
	public void softDelete(int id) {
		run(s -> {
			Employee e = s.get(Employee.class, id);
			if (e != null) {
				e.setDeleted(true);
				e.setStatus("INACTIVE");
			}
		});
	}

	public long countActive() {
		return read(s -> s.createQuery("select count(e) from Employee e where e.deleted = false", Long.class)
				.uniqueResult());
	}

	/** rows of {departmentName, count} */
	public List<Object[]> countByDepartment() {
		return read(s -> s.createQuery(
				"select d.name, count(e) from Employee e join e.department d where e.deleted = false "
						+ "group by d.name order by d.name", Object[].class).list());
	}
}
