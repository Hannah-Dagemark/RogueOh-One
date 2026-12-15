/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.game.combat;

/**
 * Represents a 16-bit collision bitmask used by the collision system to filter entity interactions.
 */
public class CollisionMask {

  /** Bitmask with all 16 bits set ({@code 0xFFFF}). */
  public static final short ALL = (short) 0xFFFF;

  private final short mask;

  private CollisionMask(short mask) {
    this.mask = mask;
  }

  /**
   * Creates a {@link Builder} initialized with {@link #ALL} bits set.
   *
   * @return a new builder starting with all bits enabled
   */
  public static Builder builder() {
    return new Builder(ALL);
  }

  /**
   * Returns the raw 16-bit collision mask value.
   *
   * @return the bitmask as a {@code short}
   */
  public short getMask() {
    return mask;
  }

  /** Bit flags identifying collision categories for entities. */
  public enum CategoryBits {
    /** World geometry and non-moving obstacles. */
    STATIC(0b1),
    /** Player-controlled entities. */
    PLAYER(0b10),
    /** Hostile entities. */
    HOSTILES(0b100);

    /** Single-bit mask value representing this category. */
    public final short mask;

    CategoryBits(int mask) {
      this.mask = (short) mask;
    }
  }

  /** Builder for constructing {@link CollisionMask} instances via bitwise operations. */
  public static class Builder {

    private short mask;

    private Builder(short initialMask) {
      this.mask = initialMask;
    }

    /**
     * Clears all bits in the mask to {@code 0}.
     *
     * @return this builder instance
     */
    public Builder clear() {
      this.mask = 0;
      return this;
    }

    /**
     * Sets the mask to all bits except the given category.
     *
     * @param category the category bit to exclude
     * @return this builder instance
     */
    public Builder allExcept(CategoryBits category) {
      this.mask = (short) (ALL & ~category.mask);
      return this;
    }

    /**
     * Sets the mask to only the given category, clearing all other bits.
     *
     * @param category the single category bit to enable
     * @return this builder instance
     */
    public Builder only(CategoryBits category) {
      this.mask = category.mask;
      return this;
    }

    /**
     * Enables the bit corresponding to the given category.
     *
     * @param category the category bit to set
     * @return this builder instance
     */
    public Builder set(CategoryBits category) {
      this.mask = (short) (this.mask | category.mask);
      return this;
    }

    /**
     * Clears the bit corresponding to the given category.
     *
     * @param category the category bit to remove
     * @return this builder instance
     */
    public Builder remove(CategoryBits category) {
      this.mask = (short) (this.mask & ~category.mask);
      return this;
    }

    /**
     * Builds an immutable {@link CollisionMask} from the current bit state.
     *
     * @return a new {@link CollisionMask} instance
     */
    public CollisionMask build() {
      return new CollisionMask(this.mask);
    }
  }
}
