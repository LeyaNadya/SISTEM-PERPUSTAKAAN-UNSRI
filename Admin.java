package model;

/** Pengguna dengan wewenang mengelola akun dan parameter sistem. */
public class Admin extends Pengguna {
    public Admin() {
        setRole("Admin");
    }

    @Override
    public String getPeran() {
        return "Admin";
    }
}
