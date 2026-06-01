import java.util.HashMap;

class Node {
    int voterId;
    String candidateName;
    Node left, right;

    Node(int voterId, String candidateName) {
        this.voterId = voterId;
        this.candidateName = candidateName;
        left = right = null;
    }
}

public class SecureVoteBST {

    Node root;
    HashMap<Integer, Boolean> voted = new HashMap<>();

    // Insert voter record
    Node insert(Node root, int voterId, String candidateName) {
        if (root == null)
            return new Node(voterId, candidateName);

        if (voterId < root.voterId)
            root.left = insert(root.left, voterId, candidateName);
        else if (voterId > root.voterId)
            root.right = insert(root.right, voterId, candidateName);

        return root;
    }

    // Search voter
    Node search(Node root, int voterId) {
        if (root == null || root.voterId == voterId)
            return root;

        if (voterId < root.voterId)
            return search(root.left, voterId);

        return search(root.right, voterId);
    }

    // Find minimum node
    Node minValue(Node root) {
        Node current = root;
        while (current.left != null)
            current = current.left;
        return current;
    }

    // Delete voter record
    Node delete(Node root, int voterId) {
        if (root == null)
            return root;

        if (voterId < root.voterId)
            root.left = delete(root.left, voterId);
        else if (voterId > root.voterId)
            root.right = delete(root.right, voterId);
        else {
            if (root.left == null)
                return root.right;
            else if (root.right == null)
                return root.left;

            Node temp = minValue(root.right);
            root.voterId = temp.voterId;
            root.candidateName = temp.candidateName;
            root.right = delete(root.right, temp.voterId);
        }
        return root;
    }

    // Display votes in sorted order
    void inorderTraversal(Node root) {
        if (root != null) {
            inorderTraversal(root.left);
            System.out.println("Voter ID: " + root.voterId +
                    " -> Candidate: " + root.candidateName);
            inorderTraversal(root.right);
        }
    }

    // Vote counting
    void voteCount(Node root, HashMap<String, Integer> result) {
        if (root != null) {
            voteCount(root.left, result);
            result.put(root.candidateName,
                    result.getOrDefault(root.candidateName, 0) + 1);
            voteCount(root.right, result);
        }
    }

    // Fraud detection
    boolean fraudDetection(int voterId) {
        if (voted.containsKey(voterId)) {
            System.out.println("Fraud Detected! Duplicate vote attempt by Voter ID "
                    + voterId);
            return true;
        }
        voted.put(voterId, true);
        return false;
    }

    // Cast vote
    void castVote(int voterId, String candidateName) {
        if (!fraudDetection(voterId)) {
            root = insert(root, voterId, candidateName);
            System.out.println("Vote cast successfully by Voter ID " + voterId);
        }
    }

    public static void main(String[] args) {

        SecureVoteBST election = new SecureVoteBST();

        // Voter Registration & Vote Casting
        election.castVote(50, "Candidate A");
        election.castVote(30, "Candidate B");
        election.castVote(70, "Candidate C");
        election.castVote(20, "Candidate A");
        election.castVote(40, "Candidate B");
        election.castVote(60, "Candidate C");
        election.castVote(80, "Candidate A");

        // Duplicate vote attempt
        election.castVote(50, "Candidate B");

        System.out.println("\nBST Inorder Traversal:");
        election.inorderTraversal(election.root);

        // Search
        int searchId = 40;
        Node found = election.search(election.root, searchId);
        if (found != null)
            System.out.println("\nVoter ID " + searchId + " Found");
        else
            System.out.println("\nVoter Not Found");

        // Delete
        System.out.println("\nDeleting Voter ID 20...");
        election.root = election.delete(election.root, 20);

        System.out.println("\nBST After Deletion:");
        election.inorderTraversal(election.root);

        // Election Results
        HashMap<String, Integer> result = new HashMap<>();
        election.voteCount(election.root, result);

        System.out.println("\nElection Results:");
        for (String candidate : result.keySet()) {
            System.out.println(candidate + " = " +
                    result.get(candidate) + " votes");
        }
    }
}