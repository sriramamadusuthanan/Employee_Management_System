package service;

import java.util.List;

import DAO_layer.DepartmentDao;
import entity.Department;
import util.ValidationException;

public class DepartmentService {

	private final DepartmentDao dao = new DepartmentDao();

	public List<Department> findAll() {
		return dao.findAll();
	}

	public Department findById(int id) {
		return dao.findById(id);
	}

	/** id 0 = create, otherwise rename */
	public void save(int id, String name) {
		if (name.isEmpty()) {
			throw new ValidationException("Department name is required.");
		}
		if (name.length() > 80) {
			throw new ValidationException("Department name is too long (max 80 characters).");
		}
		if (dao.existsByName(name, id)) {
			throw new ValidationException("A department named \"" + name + "\" already exists.");
		}
		if (id == 0) {
			dao.save(new Department(name));
		} else {
			Department d = dao.findById(id);
			if (d == null) {
				throw new ValidationException("Department not found.");
			}
			d.setName(name);
			dao.update(d);
		}
	}

	public void delete(int id) {
		if (dao.countEmployees(id) > 0) {
			throw new ValidationException("This department still has employees. Move them first.");
		}
		dao.delete(id);
	}
}
