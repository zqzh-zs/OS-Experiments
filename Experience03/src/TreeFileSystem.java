import java.util.*;

class FileNode {
    String name;
    boolean isDirectory;
    String permission; // 3-digit binary string (e.g., 110)
    List<FileNode> children;
    FileNode parent;
    int length = 0;
    int readPointer = 0;
    int writePointer = 0;

    public FileNode(String name, boolean isDirectory, String permission) {
        this.name = name;
        this.isDirectory = isDirectory;
        this.permission = permission;
        if (isDirectory) {
            children = new ArrayList<>();
        }
    }

    public boolean hasPermission(int index) {
        return permission.charAt(index) == '1';
    }
}

class User {
    String username;
    List<FileNode> afd = new ArrayList<>();
    FileNode homeDirectory;

    public User(String username, FileNode homeDirectory) {
        this.username = username;
        this.homeDirectory = homeDirectory;
    }

    public boolean openFile(FileNode file) {
        if (afd.size() < 5) {
            afd.add(file);
            return true;
        }
        return false;
    }

    public void closeFile(String name) {
        afd.removeIf(f -> f.name.equals(name));
    }

    public boolean isOpen(String name) {
        return afd.stream().anyMatch(f -> f.name.equals(name));
    }
}

public class TreeFileSystem {
    static Map<String, User> users = new HashMap<>();
    static FileNode root = new FileNode("root", true, "111");
    static Scanner scanner = new Scanner(System.in);
    static User currentUser;
    static FileNode currentDir;

    public static void main(String[] args) {
        initUsers();
        System.out.println("====== 欢迎使用树型结构的模拟文件系统 ======");
        login();
        while (true) {
            showDirectory(currentDir);
            showMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> create();
                case 2 -> delete();
                case 3 -> open();
                case 4 -> close();
                case 5 -> read();
                case 6 -> write();
                case 7 -> changeDir();
                case 8 -> goBack();
                case 9 -> exit();
                default -> System.out.println("无效选项，请重试。");
            }
        }
    }

    static void initUsers() {
        for (int i = 1; i <= 10; i++) {
            FileNode userDir = new FileNode("user" + i, true, "111");
            userDir.parent = root;
            root.children.add(userDir);
            users.put("user" + i, new User("user" + i, userDir));
        }
    }

    static void login() {
        while (true) {
            System.out.print("请输入用户名：");
            String name = scanner.nextLine();
            if (users.containsKey(name)) {
                currentUser = users.get(name);
                currentDir = currentUser.homeDirectory;
                System.out.println("登录成功，当前目录：/root/" + name);
                return;
            } else {
                System.out.println("无此用户。");
            }
        }
    }

    static void showMenu() {
        System.out.println("\n请选择操作：");
        System.out.println("1. 创建文件/目录");
        System.out.println("2. 删除文件/目录");
        System.out.println("3. 打开文件");
        System.out.println("4. 关闭文件");
        System.out.println("5. 读取文件");
        System.out.println("6. 写入文件");
        System.out.println("7. 进入子目录");
        System.out.println("8. 返回上级目录");
        System.out.println("9. 保存并退出");
        System.out.print("输入选项编号：");
    }

    static void showDirectory(FileNode dir) {
        System.out.println("\n当前目录内容：/");
        for (FileNode f : dir.children) {
            System.out.printf("[%s] %s | 权限：%s | 长度：%d\n",
                    f.isDirectory ? "目录" : "文件", f.name, f.permission, f.length);
        }
    }

    static void create() {
        System.out.print("请输入名称：");
        String name = scanner.nextLine();
        System.out.print("是否为目录？(y/n)：");
        boolean isDir = scanner.nextLine().equalsIgnoreCase("y");
        System.out.print("请输入三位保护码(rwx，如111)：");
        String perm = scanner.nextLine();
        FileNode newNode = new FileNode(name, isDir, perm);
        newNode.parent = currentDir;
        currentDir.children.add(newNode);
        System.out.println((isDir ? "目录" : "文件") + "创建成功。");
    }

    static void delete() {
        System.out.print("请输入要删除的名称：");
        String name = scanner.nextLine();
        for (Iterator<FileNode> it = currentDir.children.iterator(); it.hasNext(); ) {
            FileNode f = it.next();
            if (f.name.equals(name)) {
                it.remove();
                System.out.println("删除成功。");
                return;
            }
        }
        System.out.println("未找到该文件/目录。");
    }

    static void open() {
        System.out.print("请输入要打开的文件名：");
        String name = scanner.nextLine();
        for (FileNode f : currentDir.children) {
            if (!f.isDirectory && f.name.equals(name)) {
                if (currentUser.openFile(f)) {
                    System.out.println("文件打开成功。");
                } else {
                    System.out.println("打开文件数已达上限。");
                }
                return;
            }
        }
        System.out.println("文件不存在。");
    }

    static void close() {
        System.out.print("请输入要关闭的文件名：");
        String name = scanner.nextLine();
        currentUser.closeFile(name);
        System.out.println("已关闭文件。");
    }

    static void read() {
        System.out.print("请输入文件名：");
        String name = scanner.nextLine();
        for (FileNode f : currentUser.afd) {
            if (f.name.equals(name)) {
                if (f.hasPermission(0)) {
                    System.out.println("读取成功，读指针位置：" + f.readPointer++);
                } else {
                    System.out.println("无读取权限。");
                }
                return;
            }
        }
        System.out.println("文件未打开。");
    }

    static void write() {
        System.out.print("请输入文件名：");
        String name = scanner.nextLine();
        for (FileNode f : currentUser.afd) {
            if (f.name.equals(name)) {
                if (f.hasPermission(1)) {
                    f.length++;
                    System.out.println("写入成功，写指针位置：" + f.writePointer++);
                } else {
                    System.out.println("无写入权限。");
                }
                return;
            }
        }
        System.out.println("文件未打开。");
    }

    static void changeDir() {
        System.out.print("请输入目录名：");
        String name = scanner.nextLine();
        for (FileNode f : currentDir.children) {
            if (f.isDirectory && f.name.equals(name)) {
                currentDir = f;
                return;
            }
        }
        System.out.println("目录不存在。");
    }

    static void goBack() {
        if (currentDir.parent != null) {
            currentDir = currentDir.parent;
        } else {
            System.out.println("已经是根目录。");
        }
    }

    static void exit() {
        System.out.println("保存成功，退出程序。\n当前目录结构已保留。再见！");
        System.exit(0);
    }
}
