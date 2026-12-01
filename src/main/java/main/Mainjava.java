package main;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class Mainjava {

	public static void main(String[] args) {
		SessionFactory sf = new Configuration()
				.configure("hibernate.cfg.xml")
				.buildSessionFactory();
		System.out.println("session factory created");
		sf.close();
	}
}
