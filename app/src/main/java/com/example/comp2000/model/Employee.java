package com.example.comp2000.model;

import com.google.gson.annotations.SerializedName;

public class Employee {
    @SerializedName("_id")
    private String id;
    private String username;
    private String password;
    private String firstname;
    private String lastname;
    private String email;
    private String contact;
    private String usertype;

    public Employee(String username,String password, String firstname, String lastname, String email, String contact, String usertype){
        this.username = username;
        this.password = password;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.contact = contact;
        this.usertype = usertype;
    }

    public Employee(String id, String username, String password, String firstname, String lastname, String email, String contact, String usertype){
        this.id = id;
        this.username = username;
        this.password = password;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.contact = contact;
        this.usertype = usertype;
    }

    //getters & setters
    public String getId() {return id;}
    //set ID not needed due to API autosetting the id when the employee is created.

//    public void setId(String id) {this.id = id;}
//    public void setId(int id) {this.id = String.valueOf(id);}

    public String getFirstname() {return firstname;}
    public void setFirstname(String firstname) {this.firstname = firstname;}

    public String getLastname() {return lastname;}
    public void setLastname(String lastname) {this.lastname = lastname;}

    public String getEmail() {return email;};
    public void setEmail(String email) {this.email = email;}

    public String getContact() {return contact;}
    public void setContact(String contact){this.contact = contact;}
    public void setContact(int contact){this.contact = String.valueOf(contact);}

    public String getUsertype(){return usertype;}
    public void setUsertype(String usertype){this.usertype = usertype;}

    public String getUsername() {return username;}

    public void setUsername(String username) {this.username = username;}

    public String getPassword() {return password;}

    public void setPassword(String password) {this.password = password;}
}
