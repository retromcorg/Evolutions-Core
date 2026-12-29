package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Sent by the server to tell the client where the border of the world it is in runs, so that the client can show it.
 * Players may be anywhere inside the union of the shapes, and the border is the outer edge of that union.
 * <p>
 * The client forgets the border whenever it changes world, so the server sends this after every world change, the
 * first one at login included, and after the respawn packet that moves the player. A world without a border needs no
 * event. An event replaces the border the client holds, and one without shapes removes it.
 * <p>
 * Only for clients from {@link org.retromc.evolutions.core.protocol.FeatureVersions#WORLD_BORDER}.
 */
public class WorldBorderEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "WORLD_BORDER";

    public List<Shape> shapes = new ArrayList<>();

    public WorldBorderEvent() {
    }

    public WorldBorderEvent(List<Shape> shapes) {
        this.shapes = shapes;
    }

    @Override
    public int getProtocol() {
        return PROTOCOL;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        JsonArray array = new JsonArray();

        for (Shape shape : shapes) {
            JsonObject o = new JsonObject();
            if (shape.type != null) {
                o.addProperty("type", shape.type);
            }
            if (Shape.CIRCLE.equals(shape.type)) {
                put(o, "x", shape.x);
                put(o, "z", shape.z);
                put(o, "radius", shape.radius);
            }
            else if (Shape.RECTANGLE.equals(shape.type)) {
                put(o, "minX", shape.minX);
                put(o, "maxX", shape.maxX);
                put(o, "minZ", shape.minZ);
                put(o, "maxZ", shape.maxZ);
            }
            array.add(o);
        }

        data.add("shapes", array);
        return data;
    }

    /**
     * Every shape sent is kept, readable or not: one of a type this version does not know keeps only its type, and a
     * field that is missing is NaN. Leaving such a shape out would move the edge of the area, so whoever draws the
     * border has to drop all of it instead when it meets one. That is what lets a later version add a type of shape.
     */
    @Override
    public void fromData(JsonObject data) {
        shapes = new ArrayList<>();
        if (!data.has("shapes") || !data.get("shapes").isJsonArray()) {
            return;
        }
        for (JsonElement element : data.getAsJsonArray("shapes")) {
            Shape shape = new Shape();
            shapes.add(shape);
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject o = element.getAsJsonObject();
            if (o.has("type") && o.get("type").isJsonPrimitive()) {
                shape.type = o.get("type").getAsString();
            }
            if (Shape.CIRCLE.equals(shape.type)) {
                shape.x = number(o, "x");
                shape.z = number(o, "z");
                shape.radius = number(o, "radius");
            }
            else if (Shape.RECTANGLE.equals(shape.type)) {
                shape.minX = number(o, "minX");
                shape.maxX = number(o, "maxX");
                shape.minZ = number(o, "minZ");
                shape.maxZ = number(o, "maxZ");
            }
        }
    }

    /** NaN and infinity cannot be written as JSON, so such a field is left out, which reads back as NaN. */
    private static void put(JsonObject o, String key, double value) {
        if (!Double.isNaN(value) && !Double.isInfinite(value)) {
            o.addProperty(key, value);
        }
    }

    private static double number(JsonObject o, String key) {
        if (!o.has(key) || !o.get(key).isJsonPrimitive() || !o.getAsJsonPrimitive(key).isNumber()) {
            return Double.NaN;
        }
        return o.get(key).getAsDouble();
    }

    /** A circle or a rectangle, in blocks. Only the fields of its own type are sent. */
    public static class Shape {
        public static final String CIRCLE = "circle";
        public static final String RECTANGLE = "rectangle";

        public String type;

        // circle: the centre and the radius
        public double x;
        public double z;
        public double radius;

        // rectangle
        public double minX;
        public double maxX;
        public double minZ;
        public double maxZ;

        public Shape() {
        }

        public static Shape circle(double x, double z, double radius) {
            Shape shape = new Shape();
            shape.type = CIRCLE;
            shape.x = x;
            shape.z = z;
            shape.radius = radius;
            return shape;
        }

        public static Shape rectangle(double minX, double maxX, double minZ, double maxZ) {
            Shape shape = new Shape();
            shape.type = RECTANGLE;
            shape.minX = minX;
            shape.maxX = maxX;
            shape.minZ = minZ;
            shape.maxZ = maxZ;
            return shape;
        }
    }

}
