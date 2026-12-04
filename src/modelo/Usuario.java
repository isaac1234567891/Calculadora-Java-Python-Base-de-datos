package modelo;

public class Usuario {
    private int idUsuario;
    private String nombre;
    private String email;
    private String contraseña;

    public Usuario() {}

    public Usuario(int idUsuario, String nombre, String email, String contraseña) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.email = email;
        this.contraseña = contraseña;
    }

    public int veriDUsuario() {
        return idUsuario;
    }

    public String verNombre() {
        return nombre;
    }

    public String verEmail() {
        return email;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getContraseña() { return contraseña; }
    public void setContraseña(String contraseña) { this.contraseña = contraseña; }
}
