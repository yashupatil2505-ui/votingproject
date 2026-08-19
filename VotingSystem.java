import java.sql.*;
import java.util.Scanner;

public class VotingSystem {
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("==========================================");
        System.out.println("    FINGERPRINT E-VOTING SYSTEM (JAVA)    ");
        System.out.println("==========================================");
        
        System.out.print("Scan Fingerprint (Enter Fingerprint ID, e.g., FP101): ");
        String scannedFingerprint = scanner.nextLine().trim();
        
        if (authenticateVoter(scannedFingerprint)) {
            System.out.println("\n[SUCCESS] Authentication Successful! Access Granted.");
            showCandidatesAndVote(scanner, scannedFingerprint);
        } else {
            System.out.println("\n[ERROR] Authentication Failed!");
            System.out.println("Reason: Either Fingerprint is invalid/unregistered or you have already voted.");
        }
        scanner.close();
    }

    public static boolean authenticateVoter(String fingerprintId) {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT * FROM voters WHERE fingerprint_hash = ? AND has_voted = 0";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, fingerprintId);
            ResultSet rs = pstmt.executeQuery();
            
            return rs.next(); 
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void showCandidatesAndVote(Scanner scanner, String fingerprintId) {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("\n--- AVAILABLE CANDIDATES ---");
            String query = "SELECT * FROM candidates";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                System.out.println(rs.getInt("candidate_id") + ". " + rs.getString("candidate_name") + " (" + rs.getString("party_name") + ")");
            }
            
            System.out.print("\nEnter Candidate ID you want to vote for: ");
            int candidateId = scanner.nextInt();
            
            conn.setAutoCommit(false);
            
            // 1. Candidate ka vote count badhayein
            String voteQuery = "UPDATE candidates SET vote_count = vote_count + 1 WHERE candidate_id = ?";
            PreparedStatement pstmt1 = conn.prepareStatement(voteQuery);
            pstmt1.setInt(1, candidateId);
            pstmt1.executeUpdate();
            
            // 2. Voter ko has_voted = 1 karein
            String updateVoterQuery = "UPDATE voters SET has_voted = 1 WHERE fingerprint_hash = ?";
            PreparedStatement pstmt2 = conn.prepareStatement(updateVoterQuery);
            pstmt2.setString(1, fingerprintId);
            pstmt2.executeUpdate();
            
            conn.commit();
            System.out.println("\n[SUCCESS] Your vote has been successfully casted!");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}