package app.omni.hub.core;

import app.omni.hub.games.PongModule;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleRegistry {
    private final List<Module> modules = new ArrayList<>();
    public ModuleRegistry() { register(new PongModule()); }
    public void register(Module module) {
        for (Module existing : modules) {
            if (existing.id().equals(module.id())) throw new IllegalArgumentException("Duplicate module ID: " + module.id());
        }
        modules.add(module);
    }
    public List<Module> all() { return Collections.unmodifiableList(modules); }
    public List<Module> byCategory(Module.Category category) {
        List<Module> result = new ArrayList<>();
        for (Module m : modules) if (m.category() == category) result.add(m);
        return result;
    }
}
