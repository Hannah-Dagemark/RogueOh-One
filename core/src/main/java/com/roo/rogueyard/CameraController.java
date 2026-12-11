/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.roo.rogueyard.shared.engine.utils.MathUtilities;

/** A dynamic camera controller that smoothly moves and zooms. */
public class CameraController extends InputAdapter {
  /** The camera lerp easing when moving toward target. */
  private static final float movementEasing = 0.995f;

  /** The lerp t value from the pointer to the target. */
  private static final float tValueCameraPrediction = 0.05f;

  /** Max world space pointer distance from the target. */
  private static final float maxPointerDistance = 40f;

  /** The camera lerp easing when zooming. */
  private static final float zoomEasing = 0.98f;

  /** The factor from the base to the max amount of zoom on the camera. */
  private final float maxZoomFactor = 1.03f;

  /**
   * The minimum distance between two subsequent targets for which the camera will teleport to the
   * new target.
   */
  private final float minTeleportDistance = 5f;

  private final OrthographicCamera camera;
  private final float baseZoom;
  private final Vector2 target;
  private final Vector3 pointerPosition;

  private float zoomTargetFactor = 0f;

  /**
   * Creates a new camera controller that controls the given camera. The target is set to the camera
   * position and the base zoom is set to the camera zoom.
   *
   * @param camera The camera to control.
   * @param baseZoom The base zoom amount of the camera.
   */
  public CameraController(OrthographicCamera camera) {
    this.camera = camera;
    this.baseZoom = camera.zoom;
    this.target = new Vector2(camera.position.x, camera.position.y);
    this.pointerPosition = new Vector3(target.x, target.y, 0);
  }

  /**
   * Updates the camera this controller is assigned to.
   *
   * @param deltaTime The elapsed time since the last update.
   */
  public void update(float deltaTime) {
    Vector3 newPointerPosition = new Vector3(pointerPosition);
    camera.unproject(newPointerPosition);
    Vector2 pointerWorldPosition = new Vector2(newPointerPosition.x, newPointerPosition.y);
    Vector2 pointerDelta =
        new Vector2(pointerWorldPosition).sub(target).clamp(0f, maxPointerDistance);
    pointerWorldPosition = new Vector2(target).add(pointerDelta);
    Vector2 effectiveTarget =
        MathUtilities.lerpVector2(target, pointerWorldPosition, tValueCameraPrediction);

    Vector2 pos = new Vector2(camera.position.x, camera.position.y);
    pos = MathUtilities.lerpVector2DTAdjusted(pos, effectiveTarget, movementEasing, deltaTime);
    camera.position.set(new Vector3(pos.x, pos.y, camera.position.z));

    float zoomTarget = MathUtilities.lerp(baseZoom, baseZoom * maxZoomFactor, zoomTargetFactor);
    camera.zoom = MathUtilities.lerpDTAdjusted(camera.zoom, zoomTarget, zoomEasing, deltaTime);

    camera.update();
  }

  /**
   * Set the camera target. Allows teleports. Calls setTarget(target, true).
   *
   * @param target The target position.
   */
  public void setTarget(Vector2 target) {
    setTarget(target, true);
  }

  /**
   * Set the camera target.
   *
   * @param target The target position.
   * @param allowTeleport If this target change should allow the camera to teleport if the distance
   *     is too big.
   */
  public void setTarget(Vector2 target, boolean allowTeleport) {
    if (allowTeleport && new Vector2(this.target).sub(target).len() > minTeleportDistance) {
      setTargetInstant(target);
    } else {
      this.target.set(target);
    }
  }

  /**
   * Set the camera target and move the camera to it instantly.
   *
   * @param target The target position.
   */
  public void setTargetInstant(Vector2 target) {
    camera.position.set(new Vector3(target.x, target.y, camera.position.z));
    this.target.set(target);
  }

  /**
   * Set the camera zoom target factor between 0 and 1. At 0 the zoom target is at the base zoom and
   * at 1 the zoom target is at its maximum.
   *
   * @param zoomTargetFactor The zoom target factor.
   */
  public void setZoomTargetFactor(float zoomTargetFactor) {
    this.zoomTargetFactor = Math.clamp(zoomTargetFactor, 0, 1);
  }

  @Override
  public boolean mouseMoved(int screenX, int screenY) {
    pointerPosition.set(new Vector3(screenX, screenY, 0));
    return false;
  }

  @Override
  public boolean touchDragged(int screenX, int screenY, int pointer) {
    pointerPosition.set(new Vector3(screenX, screenY, 0));
    return false;
  }
}
