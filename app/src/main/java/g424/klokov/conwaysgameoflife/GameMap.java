package g424.klokov.conwaysgameoflife;

public class GameMap {
    private int id;
    private String name;
    private int width;
    private int height;
    private String cells;
    private long created_at;
    private long updated_at;

    public GameMap() {}

    public GameMap(int id, String name, int width, int height, String cells, long created_at, long updated_at) {
        this.id = id;
        this.name = name;
        this.width = width;
        this.height = height;
        this.cells = cells != null ? cells : "";
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }

    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }

    public String getCells() { return cells; }
    public void setCells(String cells) { this.cells = cells != null ? cells : ""; }

    public long getCreated_at() { return created_at; }
    public void setCreated_at(long created_at) { this.created_at = created_at; }

    public long getUpdated_at() { return updated_at; }
    public void setUpdated_at(long updated_at) { this.updated_at = updated_at; }
}
