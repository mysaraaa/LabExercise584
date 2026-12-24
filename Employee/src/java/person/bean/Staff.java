package person.bean;

import java.io.Serializable;

public class Staff implements Serializable {

    private int age;
    private String firstname;
    private String lastname;

    public Staff() {
    }

    public Staff(String firstname, String lastname, int age) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.age = age;
    }

    public int getAge() { return age; }
    public String getFirstname() { return firstname; }
    public String getLastname() { return lastname; }

    public void setAge(int age) { this.age = age; }
    public void setFirstname(String firstname) { this.firstname = firstname; }
    public void setLastname(String lastname) { this.lastname = lastname; }

    public String getFullName() {
        return firstname + " " + lastname;
    }

    public String getAgeCategory() {
        if (age < 18) {
            return "Child";
        } else if (age < 60) {
            return "Adult";
        } else {
            return "Senior";
        }
    }
}