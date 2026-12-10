package DAO_layer;

import java.util.List;

import entity.Department;

public class DepartmentDao extends BaseDao {

	public void save(Department department) {
		run(s -> s.persist(department));
	}

	public void update(Department department) {
		run(s -> s.merge(department));
	}

	public Department findById(int id) {
		return read(s -> s.get(Department.class, id));
	}

	public Department findByName(String name) {
		return read(s -> s.createQuery("from Department where name = :name", Department.class)
				.setParameter("name", name).uniqueResult());
	}

	public List<Department> findAll() {
		return read(s -> s.createQuery("from Department order by name", Department.class).list());
	}

	public boolean existsByName(String name, int excludeId) {
		return read(s -> s.createQuery(
				"select count(d) from Department d where lower(d.name) = :n and d.id <> :id", Long.class)
				.setParameter("n", name.toLowerCase()).setParameter("id", excludeId).uniqueResult() > 0);
	}

	/** counts every employee (also soft-deleted ones) because the foreign key still points to the department */
	public long countEmployees(int departmentId) {
		return read(s -> s.createQuery("select count(e) from Employee e where e.department.id = :id", Long.class)
				.setParameter("id", departmentId).uniqueResult());
	}

	public void delete(int id) {
		run(s -> {
			Department d = s.get(Department.class, id);
			if (d != null) {
				s.remove(d);
			}
		});
	}

	public long count() {
		return read(s -> s.createQuery("select count(d) from Department d", Long.class).uniqueResult());
	}
}
