import java.util.ArrayList;

/**
 * Represents a single family member (vertex) in the rooted family tree.
 * Each node stores both its own resource value and the two Tree DP states
 * needed so its parent can solve the optimization problem in O(1) per child.
 */
public class Node {
    String id;                  // Unique identifier/name for the family member
    long resourceValue;         // Non-negative resource value (long prevents 32-bit overflow)
    ArrayList<Node> children;   // Direct child members in the rooted tree
    long includeValue;          // Best total in this subtree if THIS member is selected
    long excludeValue;          // Best total in this subtree if THIS member is NOT selected

    public Node(String id, long resourceValue) {
        this.id = id;
        this.resourceValue = resourceValue;
        this.children = new ArrayList<Node>(); // Empty list initially (leaf node until children are added)
        this.includeValue = 0;
        this.excludeValue = 0;
    }
}
