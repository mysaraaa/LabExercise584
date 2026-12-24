package bean;

import java.io.Serializable;

public class LoginBean implements Serializable {
    private String userName;
    private String password;

    public LoginBean() {}

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
