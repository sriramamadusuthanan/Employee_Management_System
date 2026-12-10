package DAO_layer;

import java.util.function.Consumer;
import java.util.function.Function;

import org.hibernate.Session;
import org.hibernate.Transaction;

import congi.HibernateUtil;

/** Opens the session, runs the work inside a transaction, commits or rolls back. */
public abstract class BaseDao {

	protected <T> T tx(Function<Session, T> work) {
		Session session = HibernateUtil.getSessionFactory().openSession();
		Transaction transaction = null;
		try {
			transaction = session.beginTransaction();
			T result = work.apply(session);
			transaction.commit();
			return result;
		} catch (RuntimeException e) {
			if (transaction != null && transaction.isActive()) {
				transaction.rollback();
			}
			throw e;
		} finally {
			session.close();
		}
	}

	protected void run(Consumer<Session> work) {
		tx(s -> {
			work.accept(s);
			return null;
		});
	}

	/** read-only work, no transaction needed */
	protected <T> T read(Function<Session, T> work) {
		Session session = HibernateUtil.getSessionFactory().openSession();
		try {
			return work.apply(session);
		} finally {
			session.close();
		}
	}
}
