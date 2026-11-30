package org.sarge.jove.scene.volume;

import static java.util.Objects.requireNonNull;

import java.util.List;

import org.sarge.jove.geometry.*;
import org.sarge.jove.geometry.Ray.Intersection;

/**
 * An <i>inverse volume</i> is the space <i>outside</i> a given volume.
 * @author Sarge
 */
public record InverseVolume(Volume volume) implements Volume {
	/**
	 * Constructor.
	 * @param volume Volume
	 */
	public InverseVolume {
		requireNonNull(volume);
	}

	@Override
	public Bounds bounds() {
		return volume.bounds();
	}

	@Override
	public boolean contains(Point p) {
		return !volume.contains(p);
	}

	@Override
	public boolean intersects(Volume volume) {
		return !this.volume.intersects(volume);
	}

	@Override
	public boolean intersects(Plane plane) {
		return !volume.intersects(plane);
	}

	@Override
	public List<Intersection> intersections(Ray ray) {
		return volume.intersections(ray);
	}

	@Override
	public Normal normal(Point intersection) {
		// TODO
		return null;
	}

	@Override
	public int hashCode() {
		return -volume.hashCode();
	}
}
