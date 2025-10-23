package com.example.algorithmvisualizer.plugins;

import com.example.algorithmvisualizer.core.VisualizerAlgorithm;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

/**
 * Loads algorithm plugins from the plugins directory and via ServiceLoader.
 */
public class PluginLoader {
    private static final String PLUGINS_DIRECTORY = "plugins";
    private final List<VisualizerAlgorithm> algorithms = new ArrayList<>();
    
    /**
     * Loads all algorithm implementations from the plugins directory and via ServiceLoader.
     */
    public void loadPlugins() {
        algorithms.clear();
        
        // First load algorithms via ServiceLoader (built-in algorithms)
        ServiceLoader<VisualizerAlgorithm> serviceLoader = ServiceLoader.load(VisualizerAlgorithm.class);
        for (VisualizerAlgorithm algorithm : serviceLoader) {
            algorithms.add(algorithm);
            System.out.println("Loaded algorithm from ServiceLoader: " + algorithm.getName());
        }
        
        // Then load algorithms from the plugins directory
        Path pluginsPath = Paths.get(PLUGINS_DIRECTORY);
        ensurePluginsDirectoryExists(pluginsPath);
        
        try {
            List<Path> jarPaths = Files.list(pluginsPath)
                .filter(path -> path.toString().endsWith(".jar"))
                .collect(Collectors.toList());
            
            for (Path jarPath : jarPaths) {
                loadAlgorithmsFromJar(jarPath);
            }
        } catch (IOException e) {
            System.err.println("Error loading plugins: " + e.getMessage());
        }
    }
    
    /**
     * Gets all loaded algorithm implementations.
     */
    public List<VisualizerAlgorithm> getAlgorithms() {
        return new ArrayList<>(algorithms);
    }
    
    /**
     * Ensures the plugins directory exists, creating it if necessary.
     */
    private void ensurePluginsDirectoryExists(Path pluginsPath) {
        if (!Files.exists(pluginsPath)) {
            try {
                Files.createDirectories(pluginsPath);
                System.out.println("Created plugins directory: " + pluginsPath.toAbsolutePath());
            } catch (IOException e) {
                System.err.println("Error creating plugins directory: " + e.getMessage());
            }
        }
    }
    
    /**
     * Loads algorithm implementations from a JAR file.
     */
    private void loadAlgorithmsFromJar(Path jarPath) {
        try {
            URL jarUrl = jarPath.toUri().toURL();
            URLClassLoader classLoader = new URLClassLoader(new URL[] { jarUrl }, getClass().getClassLoader());
            
            try (JarFile jarFile = new JarFile(jarPath.toFile())) {
                // Load using ServiceLoader from the JAR
                ServiceLoader<VisualizerAlgorithm> jarServiceLoader = 
                    ServiceLoader.load(VisualizerAlgorithm.class, classLoader);
                
                for (VisualizerAlgorithm algorithm : jarServiceLoader) {
                    algorithms.add(algorithm);
                    System.out.println("Loaded algorithm from JAR: " + algorithm.getName());
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading JAR: " + jarPath + ": " + e.getMessage());
        }
    }
} 