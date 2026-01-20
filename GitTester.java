import java.io.File;
import java.io.IOException;

public class GitTester {
    public static void main(String[] args) throws IOException {
        String repo = "GP4Repo";

        if (new File(repo).exists()) {
            Utils.deleteDirectory(repo);
        }

        System.out.println("---Init + make files + refresh---");
        Git.initializeRepo(repo);

        Utils.makeFile(repo + "/note.txt", "this is a note");
        Utils.makeFile(repo + "/data.txt", "random data");
        Utils.makeDir(repo + "/folder");
        Utils.makeFile(repo + "/folder/inside.txt", "something inside");

        Git.refresh(repo);

        System.out.println("INDEX CONTENTS:\n" + Utils.readFile(repo + "/git/index"));
        System.out.println("Objects count after refresh: " + countFiles(repo + "/git/objects"));
        System.out.println();

        System.out.println("---GP-4.1 Root Tree---");
        Git.recursiveBuildTree(repo);

        String rootTree = Git.getRootTreeHash();
        System.out.println("Root Tree Hash: " + rootTree);

        Git.verifyRootTree(repo);
        System.out.println("GP-4.1 PASSED\n");

        System.out.println("---GP-4.2 Commit---");
        String commit1 = Git.commit(repo, "Ryan", "first commit");
        System.out.println("Commit1 Hash: " + commit1);

        String head1 = Utils.readFile(repo + "/git/HEAD").trim();
        System.out.println("HEAD after commit1: " + head1);
        if (!head1.equals(commit1)) {
            throw new IOException("GP-4.2 FAILED: HEAD did not update to commit1");
        }

        String commit1Content = Utils.readFile(repo + "/git/objects/" + commit1);
        System.out.println("\nCommit1 contents:\n" + commit1Content);

        Utils.deleteFile(repo + "/data.txt");
        Utils.makeFile(repo + "/data.txt", "random data but changed");

        String commit2 = Git.commit(repo, "Ryan", "second commit");
        System.out.println("\nCommit2 Hash: " + commit2);

        String commit2Content = Utils.readFile(repo + "/git/objects/" + commit2);
        System.out.println("\nCommit2 contents:\n" + commit2Content);

        if (!commit2Content.contains("parent: " + commit1)) {
            throw new IOException("GP-4.2 FAILED: commit2 does not reference commit1 as parent");
        }
        System.out.println("GP-4.2 PASSED\n");


        System.out.println("---GP-4.3 Wrapper---");
        String wrapperRepo = "WrapperRepo";

        if (new File(wrapperRepo).exists()) {
            Utils.deleteDirectory(wrapperRepo);
        }

        GitWrapper gw = new GitWrapper(wrapperRepo);
        gw.init();

        Utils.makeFile(wrapperRepo + "/hello.txt", "hello world");
        Utils.makeDir(wrapperRepo + "/stuff");
        Utils.makeFile(wrapperRepo + "/stuff/info.txt", "info one");

        gw.add(wrapperRepo + "/hello.txt");
        gw.add(wrapperRepo + "/stuff/info.txt");

        String wCommit1 = gw.commit("Ryan", "wrapper commit 1");
        System.out.println("Wrapper Commit1: " + wCommit1);

        Utils.deleteFile(wrapperRepo + "/stuff/info.txt");
        Utils.makeFile(wrapperRepo + "/stuff/info.txt", "info two");
        gw.add(wrapperRepo + "/stuff/info.txt");

        String wCommit2 = gw.commit("Ryan", "wrapper commit 2");
        System.out.println("Wrapper Commit2: " + wCommit2);

        gw.checkout(wCommit1);

        String afterCheckout = Utils.readFile(wrapperRepo + "/stuff/info.txt").trim();
        System.out.println("stuff/info.txt after checkout(commit1): " + afterCheckout);

        if (!afterCheckout.equals("info one")) {
            throw new IOException("GP-4.3 FAILED: checkout did not restore the older file content");
        }

        System.out.println("GP-4.3 PASSED\n");
        System.out.println("All milestone tests passed.");
    }

    private static int countFiles(String path) {
        File f = new File(path);
        File[] items = f.listFiles();
        if (items == null) {
            return 0;
        }
        return items.length;
    }
}
