import java.util.ArrayList;
import java.util.HashSet;

/**
 * Implements Include/Exclude Tree Dynamic Programming (postorder traversal),
 * selected member reconstruction, and O(n) adjacency verification.
 */
public class TreeDP {

    /**
     * Computes includeValue and excludeValue for every node in O(n) time
     * using recursive postorder traversal (children are processed before parent).
     *
     * Formulas:
     *   Include[node] = node.resourceValue + sum(Exclude[child])
     *   Exclude[node] = sum(max(Include[child], Exclude[child]))
     */
    public static void calculateDP(Node currentNode) {
        if (currentNode == null) {
            return;
        }

        // Start includeTotal with this member's own value; excludeTotal starts at 0
        long includeTotal = currentNode.resourceValue;
        long excludeTotal = 0;

        // Postorder traversal: solve all child subtrees BEFORE computing currentNode's DP values.
        // Because subtrees are independent once currentNode's state is fixed, we can simply sum them.
        for (int i = 0; i < currentNode.children.size(); i++) {
            Node childNode = currentNode.children.get(i);
            calculateDP(childNode); // Recursively compute child's includeValue and excludeValue first

            // Constraint: if currentNode is selected, no direct child can be selected -> must use child.excludeValue
            includeTotal += childNode.excludeValue;

            // If currentNode is NOT selected, each child is free to be included or excluded -> pick maximum
            excludeTotal += Math.max(childNode.includeValue, childNode.excludeValue);
        }

        // Save both optimal subtree results directly inside the Node
        currentNode.includeValue = includeTotal;
        currentNode.excludeValue = excludeTotal;
    }

    /**
     * Returns the maximum possible resource allocation from the root after DP.
     */
    public static long getMaximumAllocation(Node rootNode) {
        if (rootNode == null) {
            return 0;
        }
        return Math.max(rootNode.includeValue, rootNode.excludeValue);
    }

    /**
     * Reconstructs the selected family members top-down in O(n) time.
     *
     * Tie-breaking rule: when includeValue == excludeValue, we exclude the node
     * (require includeValue > excludeValue to select) so unnecessary 0-value nodes
     * are not picked and child subtrees remain unconstrained.
     */
    public static void findSelectedNodes(Node currentNode, boolean isParentSelected, ArrayList<Node> selectedMembers) {
        if (currentNode == null) {
            return;
        }

        boolean selectCurrent = false;

        // We can only select currentNode when:
        // 1. Its parent was NOT selected (!isParentSelected), AND
        // 2. Including currentNode strictly beats excluding it (tie-breaker prefers Exclude).
        if (!isParentSelected && currentNode.includeValue > currentNode.excludeValue) {
            selectCurrent = true;
            selectedMembers.add(currentNode);
        }

        // Propagate currentNode's actual decision down as isParentSelected for all direct children
        for (int i = 0; i < currentNode.children.size(); i++) {
            findSelectedNodes(currentNode.children.get(i), selectCurrent, selectedMembers);
        }
    }

    /**
     * Verifies in O(n) time that no two adjacent nodes (parent and direct child)
     * are both present in selectedMembers, and that no duplicates exist.
     * Using a HashSet turns each membership check from O(n) (ArrayList.contains) into O(1).
     */
    public static boolean verifyAdjacencyRule(Node rootNode, ArrayList<Node> selectedMembers) {
        HashSet<Node> selectedSet = new HashSet<Node>(selectedMembers);
        if (selectedSet.size() != selectedMembers.size()) {
            return false; // Duplicate member found in selection
        }
        return checkSubtreeAdjacency(rootNode, false, selectedSet);
    }

    // Preorder DFS checking that parent and child are never both selected (runs in O(n) total time)
    private static boolean checkSubtreeAdjacency(Node currentNode, boolean isParentSelected, HashSet<Node> selectedSet) {
        if (currentNode == null) {
            return true;
        }

        boolean isCurrentSelected = selectedSet.contains(currentNode); // O(1) average lookup
        if (isParentSelected && isCurrentSelected) {
            return false; // Violation: adjacent parent and child are both selected
        }

        for (int i = 0; i < currentNode.children.size(); i++) {
            if (!checkSubtreeAdjacency(currentNode.children.get(i), isCurrentSelected, selectedSet)) {
                return false;
            }
        }
        return true;
    }
}
