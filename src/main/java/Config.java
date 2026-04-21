public class Config {
    private final String dbFileName;
    private final String dir;

    public Config(String dbFileName, String dir) {
        this.dbFileName = dbFileName;
        this.dir = dir;
    }

    public String getDbFileName() {
        return dbFileName;
    }

    public String getDir() {
        return dir;
    }

}
