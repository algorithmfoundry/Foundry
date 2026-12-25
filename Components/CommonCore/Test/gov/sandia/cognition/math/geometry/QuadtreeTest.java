/*
 * File:                QuadtreeTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright May 21, 2008, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.math.geometry;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import junit.framework.TestCase;

/**
 *
 * @author Justin Basilico
 */
public class QuadtreeTest extends TestCase
{
    protected Random random;
    public QuadtreeTest(String testName)
    {
        super(testName);
        
        this.random = new Random(1);
    }
    
    public void testConstructors()
    {
        int splitThreshold = Quadtree.DEFAULT_SPLIT_THRESHOLD;
        Quadtree<Vector> instance = new Quadtree<Vector>();
        assertEquals(splitThreshold, instance.getSplitThreshold());
        
        splitThreshold /= 2;
        instance = new Quadtree<Vector>(splitThreshold);
        assertEquals(splitThreshold, instance.getSplitThreshold());
        
        ArrayList<Vector2> items = new ArrayList<Vector2>();
        
        for (int i = 0; i < 100; i++)
        {
            items.add(new Vector2(this.random.nextDouble(), this.random.nextDouble()));
        }
        
        instance = new Quadtree<Vector>(2, items);
    }

    /**
     * Test of add method, of class Quadtree.
     */
    public void testAdd()
    {
        Quadtree<Vector> instance = new Quadtree<Vector>();
        Vector2 item1 = new Vector2(1.0, 1.0);
        Vector2 item2 = new Vector2(-1.0, 5.0);
        Vector2 item3 = new Vector2(0.0, 1.0);
        
        assertFalse(instance.boundsContain(item1));
        assertFalse(instance.boundsContain(item2));
        assertFalse(instance.boundsContain(item3));
        
        instance.add(item1);
        assertTrue(instance.boundsContain(item1));
        assertFalse(instance.boundsContain(item2));
        assertFalse(instance.boundsContain(item3));
        
        instance.add(item2);
        assertTrue(instance.boundsContain(item1));
        assertTrue(instance.boundsContain(item2));
        assertTrue(instance.boundsContain(item3));
        
        instance.setSplitThreshold(1);
        assertTrue(instance.boundsContain(item1));
        assertTrue(instance.boundsContain(item2));
        assertTrue(instance.boundsContain(item3));
    }

    /**
     * Test of addAll method, of class Quadtree.
     */
    public void testAddAll()
    {
        Quadtree<Vector> instance = new Quadtree<Vector>();
        Vector2 item1 = new Vector2(1.0, 1.0);
        Vector2 item2 = new Vector2(-1.0, 5.0);
        Vector2 item3 = new Vector2(0.0, 1.0);
        Vector2 item4 = new Vector2(0.0, -1.0);
        
        assertFalse(instance.boundsContain(item1));
        assertFalse(instance.boundsContain(item2));
        assertFalse(instance.boundsContain(item3));
        assertFalse(instance.boundsContain(item4));
        
        ArrayList<Vector2> items = new ArrayList<Vector2>();
        instance.addAll(items);
        assertFalse(instance.boundsContain(item1));
        assertFalse(instance.boundsContain(item2));
        assertFalse(instance.boundsContain(item3));
        assertFalse(instance.boundsContain(item4));
        
        items.add(item1);
        items.add(item2);
        items.add(item3);
        instance.addAll(items);
        assertTrue(instance.boundsContain(item1));
        assertTrue(instance.boundsContain(item2));
        assertTrue(instance.boundsContain(item3));
        assertFalse(instance.boundsContain(item4));
    }

    /**
     * Test of convertTo2D method, of class Quadtree.
     */
    public void testConvertTo2D()
    {
        Quadtree<Vector> instance = new Quadtree<Vector>();
        Vector2 item = new Vector2(random.nextDouble(), random.nextDouble());
        Vector2 result = instance.convertTo2D(item);
        assertEquals(item, result);
        
        boolean exceptionThrown = false;
        try
        {
            instance.convertTo2D(new Vector3());
        }
        catch (IllegalArgumentException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
    }

    /**
     * Test of find method, of class Quadtree.
     */
    public void testFind()
    {
        Quadtree<Vector> instance = new Quadtree<Vector>(2);
        Vector2 item1 = new Vector2(1.0, 1.0);
        Vector2 item2 = new Vector2(-1.0, 5.0);
        Vector2 item3 = new Vector2(0.0, 1.0);
        Vector2 item4 = new Vector2(0.0, -1.0);
        
        assertNull(instance.find(item1));
        assertNull(instance.find(item2));
        assertNull(instance.find(item3));
        assertNull(instance.find(item4));
        
        instance.add(item1);
        
        assertSame(instance.getRoot(), instance.find(item1));
        assertNull(instance.find(item2));
        assertNull(instance.find(item3));
        assertNull(instance.find(item4));
        
        instance.add(item2);
        assertSame(instance.getRoot(), instance.find(item1));
        assertSame(instance.getRoot(), instance.find(item2));
        assertSame(instance.getRoot(), instance.find(item3));
        assertNull(instance.find(item4));
        
        instance.add(item3);
        assertNotSame(instance.getRoot(), instance.find(item1));
        assertNotSame(instance.getRoot(), instance.find(item2));
        assertNotSame(instance.getRoot(), instance.find(item3));
        assertNull(instance.find(item4));
        assertSame(instance.find(item1), instance.find(item3));
        assertNotSame(instance.find(item1), instance.find(item2));
        assertEquals(1, instance.find(item1).getDepth());
        assertEquals(1, instance.find(item2).getDepth());
        assertEquals(1, instance.find(item3).getDepth());
        
        instance.add(item2);
        instance.add(item2);
        instance.add(item2);
        assertEquals(1, instance.find(item1).getDepth());
        assertEquals(1, instance.find(item2).getDepth());
        assertEquals(1, instance.find(item3).getDepth());
        
        instance.add(item4);
        assertEquals(2, instance.find(item1).getDepth());
        assertEquals(1, instance.find(item2).getDepth());
        assertEquals(2, instance.find(item3).getDepth());
        assertEquals(2, instance.find(item4).getDepth());
        
        instance.setSplitThreshold(10);
        assertSame(instance.getRoot(), instance.find(item1));
        assertSame(instance.getRoot(), instance.find(item2));
        assertSame(instance.getRoot(), instance.find(item3));
        assertSame(instance.getRoot(), instance.find(item4));
    }
    
    public void testFindNodes()
    {
        
        Quadtree<Vector> instance = new Quadtree<Vector>(2);
        instance.add(new Vector2(1.0, 1.0));
        instance.add(new Vector2(-1.0, 5.0));
        instance.add(new Vector2(0.0, 1.0));
        instance.add(new Vector2(0.0, -1.0));
        
        LinkedList<Quadtree<Vector>.Node> result = instance.findNodes(
            new Rectangle2D.Double(-10.0, -10.0, 20, 20));
        
        assertEquals(1, result.size());
    }
    
    /**
     * Test of isInBounds method, of class Quadtree.
     */
    public void testIsInBounds()
    {
        Quadtree<Vector> instance = new Quadtree<Vector>(2);
        Vector2 item1 = new Vector2(1.0, 1.0);
        Vector2 item2 = new Vector2(-1.0, 5.0);
        Vector2 item3 = new Vector2(0.0, 1.0);
        Vector2 item4 = new Vector2(0.0, -1.0);
        
        assertFalse(instance.boundsContain(0.0, 0.0));
        assertFalse(instance.boundsContain(item1));
        assertFalse(instance.boundsContain(item2));
        assertFalse(instance.boundsContain(item3));
        assertFalse(instance.boundsContain(item4));
        
        instance.add(item1);
        assertTrue(instance.boundsContain(item1));
        assertFalse(instance.boundsContain(item2));
        assertFalse(instance.boundsContain(item3));
        assertFalse(instance.boundsContain(item4));
        
        instance.add(item2);
        assertTrue(instance.boundsContain(item1));
        assertTrue(instance.boundsContain(item2));
        assertTrue(instance.boundsContain(item3));
        assertFalse(instance.boundsContain(item4));
    }
    
    /**
     * Test of getSplitThreshold method, of class Quadtree.
     */
    public void testGetSplitThreshold()
    {
        this.testSetSplitThreshold();
    }

    /**
     * Test of setSplitThreshold method, of class Quadtree.
     */
    public void testSetSplitThreshold()
    {
        int splitThreshold = Quadtree.DEFAULT_SPLIT_THRESHOLD;
        Quadtree<Vector2> instance = new Quadtree<Vector2>();
        assertEquals(splitThreshold, instance.getSplitThreshold());
        
        splitThreshold = 1;
        instance.setSplitThreshold(splitThreshold);
        assertEquals(splitThreshold, instance.getSplitThreshold());
        
        splitThreshold = 100;
        instance.setSplitThreshold(splitThreshold);
        assertEquals(splitThreshold, instance.getSplitThreshold());
        
        boolean exceptionThrown = false;
        try
        {
            instance.setSplitThreshold(0);
        }
        catch (IllegalArgumentException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
    }
    
    /**
     * Test of getRoot method, of class Quadtree.
     */
    public void testGetRoot()
    {
        Quadtree<Vector2> instance = new Quadtree<Vector2>();
        assertNotNull(instance.getRoot());
    }

    /**
     * Creates random points, some of them repeated.
     *
     * @param   count The number of points.
     * @param   gridSize If positive, the points are on a grid with this many
     *      steps per unit, so that many are on the edges of nodes.
     * @return  The points.
     */
    private ArrayList<Vector2> createPoints(
        final int count,
        final int gridSize)
    {
        final ArrayList<Vector2> result = new ArrayList<Vector2>(count);
        for (int i = 0; i < count; i++)
        {
            result.add(new Vector2(this.nextCoordinate(gridSize),
                this.nextCoordinate(gridSize)));
        }
        return result;
    }

    /**
     * Creates a random coordinate from -1 to 1.
     *
     * @param   gridSize The steps per unit, or zero to not use a grid.
     * @return  The coordinate.
     */
    private double nextCoordinate(
        final int gridSize)
    {
        return gridSize > 0
            ? (this.random.nextInt(2 * gridSize + 1) - gridSize)
                / (double) gridSize
            : 2.0 * this.random.nextDouble() - 1.0;
    }

    /**
     * Asserts that two collections have the same objects, in any order.
     *
     * @param   expected The expected objects.
     * @param   actual The actual objects.
     */
    private static void assertSameItems(
        final Collection<? extends Vector> expected,
        final Collection<? extends Vector> actual)
    {
        assertEquals(expected.size(), actual.size());
        final Set<Vector> remaining = Collections.newSetFromMap(
            new IdentityHashMap<Vector, Boolean>());
        remaining.addAll(expected);
        for (Vector item : actual)
        {
            assertTrue(remaining.remove(item));
        }
    }

    /**
     * Asserts that a node and the nodes below it are consistent.
     *
     * @param   instance The tree.
     * @param   node The node.
     */
    private static void assertNodeIsValid(
        final Quadtree<Vector> instance,
        final Quadtree<Vector>.Node node)
    {
        for (Vector item : node.getItems())
        {
            assertTrue(node.isInBounds(item));
        }

        if (node.isLeaf())
        {
            assertTrue(node.getChildren().isEmpty());
            assertTrue(node.getLocalCount() <= instance.getSplitThreshold()
                || node.areLocalItemsSame());
            assertEquals(node.getLocalCount() == 0, node.isEmpty());
            for (Vector item : node.getLocalItems())
            {
                assertSame(node, instance.find(item));
            }
        }
        else
        {
            assertEquals(0, node.getLocalCount());
            assertFalse(node.isEmpty());
            assertFalse(node.areLocalItemsSame());
            assertEquals(Arrays.asList(node.getLowerLeft(),
                node.getLowerRight(), node.getUpperLeft(),
                node.getUpperRight()), node.getChildren());
            for (Quadtree<Vector>.Node child : node.getChildren())
            {
                assertSame(node, child.getParent());
                assertEquals(node.getDepth() + 1, child.getDepth());
                assertNodeIsValid(instance, child);
            }
        }
    }

    /**
     * Test of findItems method, of class Quadtree, against checking every item.
     */
    public void testFindItems()
    {
        for (int trial = 0; trial < 200; trial++)
        {
            final int gridSize = trial % 2 == 0 ? 4 : 0;
            final ArrayList<Vector2> items =
                this.createPoints(1 + this.random.nextInt(60), gridSize);
            final Quadtree<Vector> instance =
                new Quadtree<Vector>(1 + this.random.nextInt(4), items);
            assertNodeIsValid(instance, instance.getRoot());
            assertSameItems(items, instance.getRoot().getItems());
            assertSameItems(items,
                instance.findItems(instance.getRoot().getBounds()));

            for (int i = 0; i < 20; i++)
            {
                final double x = this.nextCoordinate(gridSize);
                final double y = this.nextCoordinate(gridSize);
                final Rectangle2D.Double rectangle = new Rectangle2D.Double(
                    x, y, Math.abs(this.nextCoordinate(gridSize)),
                    Math.abs(this.nextCoordinate(gridSize)));
                final ArrayList<Vector2> expected = new ArrayList<Vector2>();
                for (Vector2 item : items)
                {
                    if (item.getX() >= x && item.getX() <= rectangle.getMaxX()
                        && item.getY() >= y
                        && item.getY() <= rectangle.getMaxY())
                    {
                        expected.add(item);
                    }
                }
                assertSameItems(expected, instance.findItems(rectangle));

                // The nodes found cover the same items.
                final ArrayList<Vector> covered = new ArrayList<Vector>();
                for (Quadtree<Vector>.Node node
                    : instance.findNodes(rectangle))
                {
                    covered.addAll(node.getItems());
                }
                assertTrue(covered.containsAll(expected));
            }
        }
    }

    /**
     * Tests searching a tree without items, and one where they are all in the
     * same place, so that its bounds have no size.
     */
    public void testFindItemsWithoutSize()
    {
        final Rectangle2D.Double rectangle =
            new Rectangle2D.Double(0.0, 0.0, 2.0, 2.0);
        final Quadtree<Vector> instance = new Quadtree<Vector>(1);
        assertTrue(instance.findItems(rectangle).isEmpty());
        assertTrue(instance.findNodes(rectangle).isEmpty());
        assertTrue(instance.getRoot().isEmpty());

        final Vector2 item = new Vector2(1.0, 1.0);
        final Vector2 same = new Vector2(1.0, 1.0);
        instance.add(item);
        instance.add(same);
        assertTrue(instance.getRoot().isLeaf());
        assertSameItems(Arrays.asList(item, same),
            instance.findItems(rectangle));
        assertEquals(Collections.singletonList(instance.getRoot()),
            instance.findNodes(rectangle));
        assertTrue(instance.findItems(
            new Rectangle2D.Double(2.0, 2.0, 1.0, 1.0)).isEmpty());
    }

    /**
     * Tests splitting points that are too close together, too far apart or not
     * finite, so that they cannot be separated.
     */
    public void testSplitCloseAndExtremePoints()
    {
        final double odd = Math.nextUp(1.0);
        final double max = Double.MAX_VALUE;
        final double[][] pairs = {
            {1.0, odd}, {odd, Math.nextUp(odd)}, {0.0, Double.MIN_VALUE},
            {-0.0, 0.0}, {-max, max}, {0.0, Double.POSITIVE_INFINITY},
            {Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY},
            {0.0, Double.NaN}};
        for (double[] pair : pairs)
        {
            final List<Vector2> items = Arrays.asList(
                new Vector2(pair[0], pair[0]), new Vector2(pair[1], pair[1]),
                new Vector2(pair[0], pair[1]));
            final Quadtree<Vector> instance =
                new Quadtree<Vector>(1, items);
            assertSameItems(items, instance.getRoot().getItems());
        }
    }

    /**
     * Tests creating a tree with initial bounds.
     */
    public void testInitialBounds()
    {
        final Rectangle2D.Double bounds =
            new Rectangle2D.Double(-1.0, -1.0, 2.0, 2.0);
        Quadtree<Vector> instance = new Quadtree<Vector>(bounds);
        assertEquals(Quadtree.DEFAULT_SPLIT_THRESHOLD,
            instance.getSplitThreshold());
        assertEquals(bounds, instance.getRoot().getBounds());
        assertTrue(instance.boundsContain(1.0, 1.0));

        // Adding an item inside of the bounds keeps them.
        instance = new Quadtree<Vector>(2, bounds);
        assertEquals(2, instance.getSplitThreshold());
        instance.add(new Vector2(0.5, 0.5));
        assertEquals(bounds, instance.getRoot().getBounds());

        // Adding one outside of the bounds extends the tree but does not change
        // the given rectangle.
        instance.add(new Vector2(3.0, 0.0));
        assertEquals(new Rectangle2D.Double(-1.0, -1.0, 4.0, 4.0),
            instance.getRoot().getBounds());
        assertEquals(new Rectangle2D.Double(-1.0, -1.0, 2.0, 2.0), bounds);
    }

    /**
     * Test of clone method, of class Quadtree.
     */
    public void testClone()
    {
        final ArrayList<Vector2> items = this.createPoints(20, 0);
        final Quadtree<Vector> instance = new Quadtree<Vector>(2, items);
        final Quadtree<Vector> clone = instance.clone();
        assertNotSame(instance.getRoot(), clone.getRoot());
        assertEquals(2, clone.getSplitThreshold());
        assertSameItems(items, clone.getRoot().getItems());

        // Changing the clone does not change the original.
        clone.add(new Vector2(0.0, 0.0));
        clone.add(new Vector2(5.0, 5.0));
        assertEquals(22, clone.getRoot().getItems().size());
        instance.setSplitThreshold(3);
        assertSameItems(items, instance.getRoot().getItems());
        assertNodeIsValid(instance, instance.getRoot());
        assertNodeIsValid(clone, clone.getRoot());
    }

    /**
     * Tests adding items one at a time and all at once, with and without
     * being in the bounds already.
     */
    public void testAddKeepsTreeValid()
    {
        final ArrayList<Vector2> items = this.createPoints(50, 0);
        final Quadtree<Vector> instance = new Quadtree<Vector>(2);
        for (Vector2 item : items)
        {
            instance.add(item);
            assertNodeIsValid(instance, instance.getRoot());
        }

        final Quadtree<Vector>.Node root = instance.getRoot();
        final Vector2 center = new Vector2(root.getBounds().getCenterX(),
            root.getBounds().getCenterY());
        instance.addAll(Collections.singletonList(center));
        items.add(center);
        assertSame(root, instance.getRoot());
        assertNodeIsValid(instance, root);
        assertSameItems(items, root.getItems());
    }

    /**
     * Test of boundsContain and boundsOverlap methods, of class Quadtree.Node.
     */
    public void testNodeBounds()
    {
        final Quadtree<Vector> instance = new Quadtree<Vector>();
        final Rectangle2D.Double inside =
            new Rectangle2D.Double(0.0, 0.0, 1.0, 1.0);
        assertFalse(instance.getRoot().boundsContain(inside));
        assertFalse(instance.getRoot().boundsOverlap(inside));

        instance.add(new Vector2(0.0, 0.0));
        instance.add(new Vector2(2.0, 2.0));
        final Quadtree<Vector>.Node root = instance.getRoot();
        assertTrue(root.boundsContain(new Point2D.Double(2.0, 2.0)));
        assertFalse(root.boundsContain(new Point2D.Double(2.0, 2.1)));
        assertTrue(root.boundsContain(inside));
        assertTrue(root.boundsContain(root.getBounds()));

        // Sticking out on each side, and then past each side.
        final double[][] corners = {{-1, 0}, {0, -1}, {1.5, 0}, {0, 1.5}};
        for (double[] corner : corners)
        {
            final Rectangle2D.Double rectangle =
                new Rectangle2D.Double(corner[0], corner[1], 1.0, 1.0);
            assertFalse(root.boundsContain(rectangle));
            assertTrue(root.boundsOverlap(rectangle));
        }
        final double[][] outside = {{-2, 0}, {0, -2}, {3, 0}, {0, 3}};
        for (double[] corner : outside)
        {
            assertFalse(root.boundsOverlap(
                new Rectangle2D.Double(corner[0], corner[1], 1.0, 1.0)));
        }
    }

    /**
     * Test of split method, of class Quadtree.
     */
    public void testSplit()
    {
        final Quadtree<Vector> instance =
            new Quadtree<Vector>(2, this.createPoints(10, 0));
        assertFalse(instance.getRoot().isLeaf());
        instance.split(null);

        boolean exceptionThrown = false;
        try
        {
            instance.split(instance.getRoot());
        }
        catch (IllegalArgumentException e)
        {
            exceptionThrown = true;
        }
        assertTrue(exceptionThrown);
        assertNull(instance.find(instance.getRoot().getBounds().getMinX(),
            instance.getRoot().getBounds().getMinY()).findChild(0.0, 0.0));
    }
}
