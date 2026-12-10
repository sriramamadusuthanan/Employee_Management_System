package entity;

import javax.persistence.*;

@Entity
@Table(name = "address")
public class Address {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(length = 150)
	private String street;
	@Column(length = 80)
	private String city;
	@Column(length = 80)
	private String state;
	@Column(length = 80)
	private String country;
	@Column(length = 15)
	private String zip;

	public Address() {
	}

	public Address(String street, String city, String state, String country, String zip) {
		this.street = street;
		this.city = city;
		this.state = state;
		this.country = country;
		this.zip = zip;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public String getStreet() { return street; }
	public void setStreet(String street) { this.street = street; }
	public String getCity() { return city; }
	public void setCity(String city) { this.city = city; }
	public String getState() { return state; }
	public void setState(String state) { this.state = state; }
	public String getCountry() { return country; }
	public void setCountry(String country) { this.country = country; }
	public String getZip() { return zip; }
	public void setZip(String zip) { this.zip = zip; }
}
