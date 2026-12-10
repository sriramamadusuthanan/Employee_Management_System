package DAO_layer;

import entity.User;

public class UserDao extends BaseDao {

	public void save(User user) {
		run(s -> s.persist(user));
	}

	/** loads the linked employee too (roles are EAGER) so the session can be closed safely */
	public User findByUsername(String username) {
		return read(s -> s.createQuery(
				"select u from User u left join fetch u.employee where lower(u.username) = :u", User.class)
				.setParameter("u", username.toLowerCase()).uniqueResult());
	}

	public User findById(int id) {
		return read(s -> s.get(User.class, id));
	}

	public boolean existsByUsername(String username) {
		return read(s -> s.createQuery("select count(u) from User u where lower(u.username) = :u", Long.class)
				.setParameter("u", username.toLowerCase()).uniqueResult() > 0);
	}

	public long count() {
		return read(s -> s.createQuery("select count(u) from User u", Long.class).uniqueResult());
	}

	public void updatePassword(int userId, String hash) {
		run(s -> {
			User u = s.get(User.class, userId);
			if (u != null) {
				u.setPassword(hash);
			}
		});
	}
}
