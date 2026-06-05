package com.example.myinventory;

public class Supplier {
    private final int id;
    private final String name;
    private final String contact;
    private final String contactName;
    private final String phone;
    private final String email;

    public Supplier(int id, String name, String contact, String contactName, String phone, String email) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.contactName = contactName;
        this.phone = phone;
        this.email = email;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }

    public String getDetailsText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Company: ").append(name);
        if (contactName != null && !contactName.isEmpty()) {
            sb.append("\nContact person: ").append(contactName);
        }
        sb.append("\nPhone / contact: ").append(contact.isEmpty() ? "—" : contact);
        if (phone != null && !phone.isEmpty() && !phone.equals(contact)) {
            sb.append("\nPhone: ").append(phone);
        }
        if (email != null && !email.isEmpty()) {
            sb.append("\nEmail: ").append(email);
        }
        return sb.toString();
    }
}
