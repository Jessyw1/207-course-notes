/**
 * A rectangle with a width and a height that can be scaled and compared by area.
 */
public class Rectangle {
  private double width;
  private double height;

  /**
   * Creates a rectangle with the given dimensions.
   *
   * @param width the rectangle's width
   * @param height the rectangle's height
   */
  public Rectangle(double width, double height) {
    this.width = width;
    this.height = height;
  }

  /**
   * Returns the area of this rectangle.
   *
   * @return the width multiplied by the height
   */
  public double area() {
    return width * height;
  }

  /**
   * Scales both the width and the height of this rectangle by the same factor.
   *
   * @param factor the amount to multiply each dimension by
   */
  public void scale(double factor) {
    width = width * factor;
    height = height * factor;
  }

  /**
   * Returns whether this rectangle has a larger area than another one.
   *
   * @param other the rectangle to compare with
   * @return true iff this rectangle's area is strictly greater than other's
   */
  public boolean isLargerThan(Rectangle other) {
    return area() > other.area();
  }
}
