import java.io.*;


public class Main {
    public static void main(String[] args) throws IOException {
        // initializes repo
        Git.initializeRepo("ProjectFolder");
        // makes test files
        Utils.makeFile("ProjectFolder/CoolFile", "RANDOM DATA");
        Utils.makeFile("ProjectFolder/otherCoolFile", "ASDFFFF");
        Utils.makeFile("ProjectFolder/otherCoolFile2", "other cool file 2");
        Utils.makeFile("ProjectFolder/CoolFile2", "RANDOM DATA PART TWOOO");
        // blob and index the files
        Git.refresh("ProjectFolder");

        // verify they match
        System.out.println("INDEX FILE CONTENTS: \n" + Utils.readFile("ProjectFolder/git/index"));
        System.out.println("HASH OF COOLFILE: " + Utils.SHA1(Utils.readFile("ProjectFolder/CoolFile")));
        System.out.println("HASH OF OTHERCOOLFILE: " + Utils.SHA1(Utils.readFile("ProjectFolder/otherCoolFile")));

        // deleting the files for those weird-ahh stretch goals. delete this if you want
        // to see the actual stuff it creates
        // clearFiles("ProjectFolder");


        Git.recursiveBuildTree("ProjectFolder");

    }

    public static void clearFiles(String repoPath) throws IOException {
        File repoDir = new File(repoPath);
        File[] items = repoDir.listFiles();

        if (items == null) {
            return;
        }

        for (int i = 0; i < items.length; i++) {
            File f = items[i];

            if (!f.getName().equals("git")) {
                Utils.deleteDirectory(f); // deletes files or folders recursively
            }
        }
    }

}
