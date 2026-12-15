package gg.kvas.client;

public final class KvasModule {
    private final String name;
    private final String description;
    private final String category;
    private final boolean implemented;
    private boolean enabled;

    public KvasModule(String name, String description, String category) {
        this(name, description, category, false);
    }

    public KvasModule(String name, String description, String category, boolean implemented) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.implemented = implemented;
    }

    public String name() { return name; }
    public String configKey() {
        return category.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_")
                + "." + name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
    }
    public String description() { return description; }
    public String category() { return category; }
    public boolean implemented() { return implemented; }
    public boolean enabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled && implemented; }
    public void toggle() { if (implemented) enabled = !enabled; }
}
