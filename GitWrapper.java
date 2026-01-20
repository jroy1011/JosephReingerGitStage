//4.3

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class GitWrapper {
    private String repoPath;

    public GitWrapper(String repoPath) {
        this.repoPath = repoPath;
    }

    public void init() throws IOException {
        Git.initializeRepo(repoPath);
    }

    public void add(String filePath) throws IOException {
        File f = new File(filePath);
        if (!f.exists()) {
            throw new IOException("File does not exist: " + filePath);
        }
        if (f.isDirectory()) {
            throw new IOException("Cannot add a directory: " + filePath);
        }

        Git.makeBlob(filePath, repoPath);
        Git.indexFile(filePath, repoPath);
    }

    public String commit(String author, String message) throws IOException {
        return Git.commit(repoPath, author, message);
    }


    public void checkout(String commitHash) throws IOException {
        String commitObjPath = repoPath + "/git/objects/" + commitHash;
        File commitObj = new File(commitObjPath);
        if (!commitObj.exists()) {
            throw new IOException("Commit object not found: " + commitHash);
        }

        String commitContent = Utils.readFile(commitObjPath);
        String rootTreeHash = readCommitField(commitContent, "tree:");
        if (rootTreeHash.equals("")) {
            throw new IOException("Commit is missing tree hash: " + commitHash);
        }

        clearWorkingDirectoryButKeepGit(repoPath);

        restoreTree(rootTreeHash);


        Utils.deleteFile(repoPath + "/git/HEAD");
        Utils.makeFile(repoPath + "/git/HEAD", commitHash);
    }

    private static String readCommitField(String commitContent, String field) {
        ArrayList<String> lines = splitLines(commitContent);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.startsWith(field)) {
                return line.substring(field.length()).trim();
            }
        }
        return "";
    }

    private void restoreTree(String treeHash) throws IOException {
        String treeObjPath = repoPath + "/git/objects/" + treeHash;
        File treeObj = new File(treeObjPath);
        if (!treeObj.exists()) {
            throw new IOException("Tree object not found: " + treeHash);
        }

        String content = Utils.readFile(treeObjPath);
        ArrayList<String> lines = splitLines(content);

        for (int i = 0; i < lines.size(); i++) {
            String row = lines.get(i);

            if (row.startsWith("blob ")) {
                String blobHash = row.substring(5, 45);
                String path = row.substring(46);

                String blobObjPath = repoPath + "/git/objects/" + blobHash;
                File blobObj = new File(blobObjPath);
                if (!blobObj.exists()) {
                    throw new IOException("Blob object missing: " + blobHash + " for file " + path);
                }

                String parentDir = getParentFolder(path);
                if (!parentDir.equals("")) {
                    makeDirs(repoPath + "/" + parentDir);
                }

                String fileContents = Utils.readFile(blobObjPath);
                Utils.makeFile(repoPath + "/" + path, fileContents);

            } 
            else if (row.startsWith("tree ")) {
                String childTreeHash = row.substring(5, 45);

                String folderPath = "";
                if (row.length() > 46) {
                    folderPath = row.substring(46);
                }
                if (!folderPath.equals("")) {
                    makeDirs(repoPath + "/" + folderPath);
                }

                restoreTree(childTreeHash);
            }
        }
    }

    private static void clearWorkingDirectoryButKeepGit(String repoPath) throws IOException {
        File repoDir = new File(repoPath);
        File[] items = repoDir.listFiles();

        if (items == null) {
            return;
        }

        for (int i = 0; i < items.length; i++) {
            File f = items[i];

            if (!f.getName().equals("git")) {
                Utils.deleteDirectory(f);
            }
        }
    }

    private static ArrayList<String> splitLines(String content) {
        ArrayList<String> lines = new ArrayList<>();

        if (content.length() > 0 && content.charAt(content.length() - 1) != '\n') {
            content += "\n";
        }

        String current = "";
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '\n') {
                if (!current.equals("")) {
                    lines.add(current);
                }
                current = "";
            }
            else {
                current += c;
            }
        }
        return lines;
    }

    private static String getParentFolder(String path) {
        int lastSlash = -1;
        for (int i = 0; i < path.length(); i++) {
            if (path.charAt(i) == '/') {
                lastSlash = i;
            }
        }
        if (lastSlash == -1) {
            return "";
        }
        return path.substring(0, lastSlash);
    }

    private static void makeDirs(String fullPath) {
        File d = new File(fullPath);
        if (!d.exists()) {
            d.mkdirs();
        }
    }

}
