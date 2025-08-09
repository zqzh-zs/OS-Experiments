import java.util.*;

class PageTableEntry {
    int pageNumber;
    int flag; // 1: 在主存, 0: 不在主存
    int memoryBlockNumber;
    String diskPosition;

    public PageTableEntry(int pageNumber, int flag, int memoryBlockNumber, String diskPosition) {
        this.pageNumber = pageNumber;
        this.flag = flag;
        this.memoryBlockNumber = memoryBlockNumber;
        this.diskPosition = diskPosition;
    }
}

public class AddressTranslationSimulator {

    static final int BLOCK_SIZE = 128;

    public static void main(String[] args) {
        // 页表初始化（共7页，0-3已装入主存）
        PageTableEntry[] pageTable = new PageTableEntry[7];
        pageTable[0] = new PageTableEntry(0, 1, 8, "011");
        pageTable[1] = new PageTableEntry(1, 1, 9, "012");
        pageTable[2] = new PageTableEntry(2, 1, 10, "013");
        pageTable[3] = new PageTableEntry(3, 1, 1, "021");
        pageTable[4] = new PageTableEntry(4, 0, -1, "022");
        pageTable[5] = new PageTableEntry(5, 0, -1, "023");
        pageTable[6] = new PageTableEntry(6, 0, -1, "121");

        // 要访问的地址（页号，单元号）
        int[][] logicalAddresses = {
                {0, 70}, {1, 50}, {2, 15}, {3, 21},
                {0, 56}, {4, 53}, {5, 23}, {1, 37},
                {2, 78}, {4, 1}, {6, 40}, {6, 84}
        };

        for (int[] addr : logicalAddresses) {
            int page = addr[0];
            int offset = addr[1];
            PageTableEntry entry = pageTable[page];

            if (entry.flag == 1) {
                int absoluteAddress = entry.memoryBlockNumber * BLOCK_SIZE + offset;
                System.out.println("逻辑地址 (" + page + ", " + offset + ") => 绝对地址: " + absoluteAddress);
            } else {
                System.out.println("* 缺页中断：页 " + page + " 不在主存（磁盘位置：" + entry.diskPosition + "）");
            }
        }
    }
}