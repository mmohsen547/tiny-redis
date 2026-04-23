public class Config {
    private final String dbFileName;
    private final String dir;
    private final String role;

    public Config(String dbFileName, String dir, String role) {
        this.dbFileName = dbFileName;
        this.dir = dir;
        this.role = role;
    }

    public String getDbFileName() {
        return dbFileName;
    }

    public String getDir() {
        return dir;
    }

    public String getRole() {
        return role;
    }

}
