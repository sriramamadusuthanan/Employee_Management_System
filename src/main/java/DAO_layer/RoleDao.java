package DAO_layer;

import java.util.List;

import entity.Role;

public class RoleDao extends BaseDao {

	public void save(Role role) {
		run(s -> s.persist(role));
	}

	public Role findByName(String name) {
		return read(s -> s.createQuery("from Role where name = :name", Role.class)
				.setParameter("name", name).uniqueResult());
	}

	public List<Role> findAll() {
		return read(s -> s.createQuery("from Role order by name", Role.class).list());
	}
}
