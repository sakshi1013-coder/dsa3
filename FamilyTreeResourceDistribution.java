import java.util.ArrayList;
import java.util.Scanner;

/**
 * DSA Case Study No. 18: Family Tree Resource Distribution
 * Provides tree construction, interactive console menu, and test suite.
 */
public class FamilyTreeResourceDistribution {

    // Recursively searches for a family member by ID using DFS (O(n) worst-case)
    public static Node findMemberById(Node currentNode, String memberId) {
        if (currentNode == null || memberId == null) {
            return null;
        }
        if (currentNode.id.equals(memberId)) {
            return currentNode;
        }
        for (int i = 0; i < currentNode.children.size(); i++) {
            Node foundNode = findMemberById(currentNode.children.get(i), memberId);
            if (foundNode != null) {
                return foundNode;
            }
        }
        return null;
    }

    // Adds a child member under an existing parent after validating tree integrity rules
    public static boolean addChild(Node rootNode, String parentId, String childId, long resourceValue) {
        if (rootNode == null) {
            System.out.println("Error: Please create the root member first.");
            return false;
        }
        if (parentId == null || parentId.trim().isEmpty() || childId == null || childId.trim().isEmpty()) {
            System.out.println("Error: Parent ID and child ID cannot be empty.");
            return false;
        }

        String cleanParentId = parentId.trim();
        String cleanChildId = childId.trim();

        // Negative weights would break standard non-negative resource allocation assumptions
        if (resourceValue < 0) {
            System.out.println("Error: Resource value must be non-negative.");
            return false;
        }
        // Prevent self-loop (a node pointing to itself as a child)
        if (cleanParentId.equals(cleanChildId)) {
            System.out.println("Error: A member cannot be its own parent.");
            return false;
        }

        // Parent must already exist in the rooted tree
        Node parentNode = findMemberById(rootNode, cleanParentId);
        if (parentNode == null) {
            System.out.println("Error: Parent ID '" + cleanParentId + "' does not exist.");
            return false;
        }

        // Ensuring every new ID is unique prevents duplicate nodes, multiple parents, and cycles
        if (findMemberById(rootNode, cleanChildId) != null) {
            System.out.println("Error: Member ID '" + cleanChildId + "' already exists.");
            return false;
        }

        parentNode.children.add(new Node(cleanChildId, resourceValue));
        return true;
    }

    // Displays the rooted family tree hierarchically
    public static void displayTree(Node currentNode, int depth) {
        if (currentNode == null) {
            return;
        }
        for (int i = 0; i < depth; i++) {
            System.out.print("  ");
        }
        System.out.println("- " + currentNode.id + " (Value: " + currentNode.resourceValue + ")");

        for (int i = 0; i < currentNode.children.size(); i++) {
            displayTree(currentNode.children.get(i), depth + 1);
        }
    }

    // Counts total members in the tree in O(n) time
    public static int countMembers(Node currentNode) {
        if (currentNode == null) {
            return 0;
        }
        int total = 1;
        for (int i = 0; i < currentNode.children.size(); i++) {
            total += countMembers(currentNode.children.get(i));
        }
        return total;
    }

    // Executes one test case in O(n) total time and prints verification details
    private static boolean runSingleTest(String testName, Node rootNode, Long expectedMax, String[] expectedIds) {
        TreeDP.calculateDP(rootNode);
        long maxAllocation = TreeDP.getMaximumAllocation(rootNode);

        ArrayList<Node> selectedMembers = new ArrayList<Node>();
        TreeDP.findSelectedNodes(rootNode, false, selectedMembers);

        long selectedSum = 0;
        for (int i = 0; i < selectedMembers.size(); i++) {
            selectedSum += selectedMembers.get(i).resourceValue;
        }

        boolean adjacencyValid = TreeDP.verifyAdjacencyRule(rootNode, selectedMembers);
        boolean sumMatchesDP = (selectedSum == maxAllocation);
        boolean maxMatches = (expectedMax == null || maxAllocation == expectedMax.longValue());

        boolean idsMatch = true;
        if (expectedIds != null) {
            if (selectedMembers.size() != expectedIds.length) {
                idsMatch = false;
            } else {
                for (int i = 0; i < expectedIds.length; i++) {
                    if (!selectedMembers.get(i).id.equals(expectedIds[i])) {
                        idsMatch = false;
                        break;
                    }
                }
            }
        }

        boolean passed = adjacencyValid && sumMatchesDP && maxMatches && idsMatch;

        System.out.println("Test: " + testName);
        System.out.println("  Total Nodes     : " + countMembers(rootNode));
        System.out.println("  Max Allocation  : " + maxAllocation);
        System.out.println("  Selected Count  : " + selectedMembers.size());
        System.out.println("  Selected Sum    : " + selectedSum);
        System.out.println("  Adjacency Valid : " + adjacencyValid);

        if (selectedMembers.size() <= 20) {
            System.out.print("  Selected Members: ");
            if (selectedMembers.isEmpty()) {
                System.out.println("(none)");
            } else {
                for (int i = 0; i < selectedMembers.size(); i++) {
                    Node member = selectedMembers.get(i);
                    System.out.print(member.id + "(" + member.resourceValue + ")");
                    if (i < selectedMembers.size() - 1) {
                        System.out.print(", ");
                    }
                }
                System.out.println();
            }
        }

        System.out.println("  Result          : " + (passed ? "PASS" : "FAIL") + "\n");
        return passed;
    }

    // Runs all normal, boundary, overflow, and large (1000+ nodes) test cases
    public static void runAllTestCases() {
        System.out.println("\n================ RUNNING ALL TEST CASES ================\n");
        int passedCount = 0;
        int totalTests = 0;

        // 1. Sample tree from case study: verifies non-greedy choice (skips B=20, C=15 to pick A, D, E, F = 51)
        totalTests++;
        Node sampleRoot = new Node("A", 10);
        addChild(sampleRoot, "A", "B", 20);
        addChild(sampleRoot, "A", "C", 15);
        addChild(sampleRoot, "B", "D", 10);
        addChild(sampleRoot, "B", "E", 1);
        addChild(sampleRoot, "C", "F", 30);
        if (runSingleTest("1. Sample Family Tree", sampleRoot, 51L, new String[]{"A", "D", "E", "F"})) {
            passedCount++;
        }

        // 2. Single-node boundary case: verifies leaf/root base case when tree has only 1 member
        totalTests++;
        Node singleRoot = new Node("Root", 42);
        if (runSingleTest("2. Single-Node Tree", singleRoot, 42L, new String[]{"Root"})) {
            passedCount++;
        }

        // 3. Two-node tree: verifies parent vs child choice picks the larger single node
        totalTests++;
        Node twoNodeRoot = new Node("P", 15);
        addChild(twoNodeRoot, "P", "C", 25);
        if (runSingleTest("3. Two-Node Tree", twoNodeRoot, 25L, new String[]{"C"})) {
            passedCount++;
        }

        // 4. Three-node chain: verifies skipping heavy middle node N2=25 to combine N1=10 + N3=20 = 30
        totalTests++;
        Node chainRoot = new Node("N1", 10);
        addChild(chainRoot, "N1", "N2", 25);
        addChild(chainRoot, "N2", "N3", 20);
        if (runSingleTest("4. Three-Node Chain", chainRoot, 30L, new String[]{"N1", "N3"})) {
            passedCount++;
        }

        // 5. Parent with multiple children: verifies selecting 1 parent (50) beats selecting all 4 children (47)
        totalTests++;
        Node starRoot = new Node("P", 50);
        addChild(starRoot, "P", "C1", 10);
        addChild(starRoot, "P", "C2", 15);
        addChild(starRoot, "P", "C3", 12);
        addChild(starRoot, "P", "C4", 10);
        if (runSingleTest("5. Parent with Multiple Children", starRoot, 50L, new String[]{"P"})) {
            passedCount++;
        }

        // 6. All-zero resource values: verifies tie-breaking rule (includeValue == excludeValue -> Exclude)
        totalTests++;
        Node zeroRoot = new Node("Z1", 0);
        addChild(zeroRoot, "Z1", "Z2", 0);
        addChild(zeroRoot, "Z1", "Z3", 0);
        addChild(zeroRoot, "Z2", "Z4", 0);
        if (runSingleTest("6. All-Zero Resource Values", zeroRoot, 0L, new String[]{})) {
            passedCount++;
        }

        // 7. Tree with multiple leaf nodes: tests mixed choices across independent branches (leaves on left, parent on right)
        totalTests++;
        Node multiLeafRoot = new Node("R", 5);
        addChild(multiLeafRoot, "R", "M1", 100);
        addChild(multiLeafRoot, "R", "M2", 100);
        addChild(multiLeafRoot, "M1", "L1", 40);
        addChild(multiLeafRoot, "M1", "L2", 40);
        addChild(multiLeafRoot, "M1", "L3", 40);
        addChild(multiLeafRoot, "M2", "L4", 30);
        addChild(multiLeafRoot, "M2", "L5", 30);
        if (runSingleTest("7. Tree with Multiple Leaf Nodes", multiLeafRoot, 220L, new String[]{"L1", "L2", "L3", "M2"})) {
            passedCount++;
        }

        // 8. Large values test: verifies 64-bit long prevents 32-bit int overflow (> 2.14 billion)
        totalTests++;
        Node overflowRoot = new Node("R", 10L);
        addChild(overflowRoot, "R", "C1", 2000000000L);
        addChild(overflowRoot, "R", "C2", 2000000000L);
        if (runSingleTest("8. Large Resource Values (long overflow check)", overflowRoot, 4000000000L, new String[]{"C1", "C2"})) {
            passedCount++;
        }

        // 9. Large tree with 1,200 nodes: verifies O(n) scalability and stack safety on larger trees
        totalTests++;
        int totalLargeNodes = 1200;
        ArrayList<Node> createdNodes = new ArrayList<Node>();
        Node largeRoot = new Node("M0", 10);
        createdNodes.add(largeRoot);

        int parentIndex = 0;
        for (int i = 1; i < totalLargeNodes; i++) {
            Node parentNode = createdNodes.get(parentIndex);
            long value = (i % 50) + 1;
            Node childNode = new Node("M" + i, value);
            parentNode.children.add(childNode); // Direct append keeps construction O(n)
            createdNodes.add(childNode);

            if (parentNode.children.size() == 3) {
                parentIndex++;
            }
        }
        if (runSingleTest("9. Large Tree (1,200 Nodes)", largeRoot, null, null)) {
            passedCount++;
        }

        System.out.println("Summary: " + passedCount + " / " + totalTests + " test cases passed.");
        System.out.println("========================================================\n");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Node rootNode = null;
        boolean running = true;

        System.out.println("=== Family Tree Resource Distribution (Tree DP) ===");

        while (running) {
            System.out.println("\n1. Create root member");
            System.out.println("2. Add child member");
            System.out.println("3. Display family tree");
            System.out.println("4. Calculate maximum resource allocation");
            System.out.println("5. Display selected family members");
            System.out.println("6. Display total allocation and number of selected members");
            System.out.println("7. Run all test cases");
            System.out.println("8. Exit");
            System.out.print("Enter choice (1-8): ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number from 1 to 8.");
                continue;
            }

            switch (choice) {
                case 1:
                    if (rootNode != null) {
                        System.out.println("A root already exists (" + rootNode.id + ").");
                        System.out.print("Replace existing tree? (y/n): ");
                        String confirm = scanner.nextLine().trim().toLowerCase();
                        if (!confirm.equals("y") && !confirm.equals("yes")) {
                            break;
                        }
                    }
                    System.out.print("Enter root member ID: ");
                    String rootId = scanner.nextLine().trim();
                    System.out.print("Enter resource value (>= 0): ");
                    try {
                        long rootValue = Long.parseLong(scanner.nextLine().trim());
                        if (rootId.isEmpty() || rootValue < 0) {
                            System.out.println("Error: Root ID must be non-empty and value must be >= 0.");
                        } else {
                            rootNode = new Node(rootId, rootValue);
                            System.out.println("Root member '" + rootNode.id + "' created.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Please enter a valid integer.");
                    }
                    break;

                case 2:
                    if (rootNode == null) {
                        System.out.println("Create the root member first (Option 1).");
                        break;
                    }
                    System.out.print("Enter parent member ID: ");
                    String parentId = scanner.nextLine().trim();
                    System.out.print("Enter child member ID: ");
                    String childId = scanner.nextLine().trim();
                    System.out.print("Enter resource value (>= 0): ");
                    try {
                        long childValue = Long.parseLong(scanner.nextLine().trim());
                        if (addChild(rootNode, parentId, childId, childValue)) {
                            System.out.println("Added '" + childId + "' under '" + parentId + "'.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Please enter a valid integer.");
                    }
                    break;

                case 3:
                    if (rootNode == null) {
                        System.out.println("Family tree is empty.");
                    } else {
                        System.out.println("\nFamily Tree:");
                        displayTree(rootNode, 0);
                    }
                    break;

                case 4:
                    if (rootNode == null) {
                        System.out.println("Family tree is empty.");
                    } else {
                        TreeDP.calculateDP(rootNode);
                        long maxAllocation = TreeDP.getMaximumAllocation(rootNode);
                        System.out.println("Root Include[" + rootNode.id + "] = " + rootNode.includeValue);
                        System.out.println("Root Exclude[" + rootNode.id + "] = " + rootNode.excludeValue);
                        System.out.println("Maximum Resource Allocation = " + maxAllocation);
                    }
                    break;

                case 5:
                    if (rootNode == null) {
                        System.out.println("Family tree is empty.");
                    } else {
                        TreeDP.calculateDP(rootNode);
                        ArrayList<Node> selectedMembers = new ArrayList<Node>();
                        TreeDP.findSelectedNodes(rootNode, false, selectedMembers);

                        System.out.println("\nSelected Family Members:");
                        if (selectedMembers.isEmpty()) {
                            System.out.println("(none)");
                        } else {
                            for (int i = 0; i < selectedMembers.size(); i++) {
                                Node member = selectedMembers.get(i);
                                System.out.println("- " + member.id + " (Value: " + member.resourceValue + ")");
                            }
                        }
                        System.out.println("Adjacency restriction valid: "
                                + TreeDP.verifyAdjacencyRule(rootNode, selectedMembers));
                    }
                    break;

                case 6:
                    if (rootNode == null) {
                        System.out.println("Family tree is empty.");
                    } else {
                        TreeDP.calculateDP(rootNode);
                        long totalAllocation = TreeDP.getMaximumAllocation(rootNode);
                        ArrayList<Node> selectedSummary = new ArrayList<Node>();
                        TreeDP.findSelectedNodes(rootNode, false, selectedSummary);

                        System.out.println("\nAllocation Summary:");
                        System.out.println("Total Family Members      : " + countMembers(rootNode));
                        System.out.println("Number of Selected Members: " + selectedSummary.size());
                        System.out.println("Total Resource Allocation : " + totalAllocation);
                    }
                    break;

                case 7:
                    runAllTestCases();
                    break;

                case 8:
                    running = false;
                    System.out.println("Exiting program.");
                    break;

                default:
                    System.out.println("Invalid choice. Please select 1 to 8.");
            }
        }

        scanner.close();
    }
}
