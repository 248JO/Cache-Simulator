package A10;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 
 */
public class RunCacheCostCalculator {

	// Students are welcome to add constants, fields, or helper methods to their
	// class. If you want additional
	// classes, feel free to put additional private classes at the end of this file.
	// (One .java file only.)

	// instance variables representing the set index, block offset, and tag numbers
	// each address should have
	private int s;
	private int b;
	private int t;

	/**
	 * This helper method computes the ceiling of log base 2 of some number n. (Any
	 * fractional log is rounded up.) For example: logBase2(8) returns 3,
	 * logBase2(9) returns 4.
	 * 
	 * This method is being provided to help students when they need to solve for x
	 * in 2^x = n.
	 * 
	 * @param n any positive integer
	 * @return the ceiling of log_2(n)
	 */
	public static int logBase2(int n) {
		int x = 0;
		long twoToTheXth = 1;
		while (twoToTheXth < n) {
			x++;
			twoToTheXth *= 2;
		}
		return x;
	}

	/**
	 * Application entry point.
	 * 
	 * @param args unused
	 * @throws FileNotFoundException 
	 */
	public static void main(String[] args) throws FileNotFoundException {

		new RunCacheCostCalculator().run();

		// all print statements in another method to print values of the best cache
		// all variables there just for printing can thus be moved

		// set and direct in different methods
		// run the cache with specific values once, maybe the proposed start values save
		// as lowest
		// start a for loop and run the cache again each time incrementing the values
		// with loop
		// if misses/hits+misses of the cache is less than the presaved miss rate then
		// replace
		// cache values that will be used for printing, once the loop is done the lowest
		// values should be left

	}

	/**
	 * Empty constructor -- feel free to add code if needed.
	 */
	public RunCacheCostCalculator() {
	}

	/**
	 * Gathers input, runs the simulation, and produces output.
	 * 
	 * @throws FileNotFoundException
	 */
	public void run() throws FileNotFoundException {

		// load addresses from file
		File userFile = new File("src/A10/addresses.txt");
		Scanner userInput = new Scanner(userFile);

		List<Integer> addressList = new ArrayList<Integer>(); // Some students may prefer a list.
		int[] addresses; // Some students may prefer an array.

		while (userInput.hasNextInt())
			addressList.add(userInput.nextInt());

		userInput.close();

		addresses = new int[addressList.size()];
		for (int i = 0; i < addressList.size(); i++)
			addresses[i] = addressList.get(i);

		// strings for deciding cache
		String[] caches = new String[] { "simulateDirectMapped", "simulateSetAssociative" };

		// variables for best cache
		double bestHitRate = 0;
		int bestHits = 0;
		int bestMisses = 1900; //***change to 4k for small or 1900 for large cache
		String bestCache = "";
		int bestSets = 0;
		int bestBlockDataBytes = 0;
		int bestSetWays = 0;

		for (int blockDataBytes = 2; blockDataBytes <= 1024; blockDataBytes *= 2) { //512 for 64 bytes, 1024, 2048
			for (int sets = 2; sets < 1000; sets *= 2) {
				for (int setWays = 1; setWays <= 8; setWays++) {
					for (String c : caches) {
						int[] results = simulateCache(c, blockDataBytes, sets, setWays, addressList);
						
						int lru = logBase2(setWays);
						int storeageBitsPerBlock = (blockDataBytes * 8) + t + 1 + lru;
						int totalCache = storeageBitsPerBlock*sets*setWays;
						
						if(totalCache < 20000) { //change to 5000 for small cache or 20k for large
						if (results[0] > bestHits) {
							bestHitRate = (results[0] / results[0] + results[1]);
							bestHits = results[0];
							bestMisses = results[1];
							bestCache = c;
							bestSets = sets;
							bestBlockDataBytes = blockDataBytes;
							bestSetWays = setWays;
						}
						
						}
					}
				}
			}
		}

		printStatements(bestCache, bestSets, bestBlockDataBytes, bestSetWays, bestHits, bestMisses);

	}

	// This is a great place for additional helper methods. Add any you like.

	/**
	 * Simulates caches
	 * @param c
	 * @param blockDataBytes
	 * @param sets
	 * @param setWays
	 * @param addressList
	 * @return
	 */
	private int[] simulateCache(String c, int blockDataBytes, int sets, int setWays, List<Integer> addressList) {
		// hits and misses
		int hits = 0;
		int misses = 0;

		// bit+storage #s
		b = logBase2(blockDataBytes); // b the number of bits for block offset
		s = logBase2(sets); // s the number of bits for set index
		t = 32 - b - s; // t the number of bits for tag
		int lru = logBase2(setWays); // the number of bits for lru

		if (c.equals("simulateDirectMapped")) {

			// cache creation block valeus are initally set and then changed as addresses
			// are processed
			List<Block> blocks = new ArrayList<Block>(sets);
			for (int i = 0; i < sets; i++) {
				blocks.add(i, new Block(-11000, 0, false));
			}

			// for each address in the list
			for (Integer n : addressList) {
				// find the desired block and tag using helper methods
				int desiredBlock = getSetIndex(n);
				int desiredTag = getTag(n, s, b);

				// if the tag is same as the address tag its a hit if not its a miss
				if (blocks.get(desiredBlock).tag == desiredTag) {
					hits++;
				} else {
					blocks.set(desiredBlock, new Block(desiredTag, 0, false));
					misses++;
				}
			}
		}

		if (c.equals("simulateSetAssociative")) {

			// cache creation a list inside of a list is used to simulate blocks inside of
			// each set values are initally set and then changed as adresses are processed
			List<List<Block>> cacheSets = new ArrayList<List<Block>>(sets);
			for (int i = 0; i < sets; i++) {
				List<Block> totalBlocks = new ArrayList<Block>();
				for (int k = 0; k < setWays; k++) {
					totalBlocks.add(new Block(-1000, 0, false));
				}
				cacheSets.add(i, totalBlocks);
			}

			// for each address
			for (Integer n : addressList) {

				// calculate desired set and tag using helper methods
				int desiredSet = getSetIndex(n);
				int desiredTag = getTag(n, s, b);

				// check if a block has the tag of the address if it does not it will be a miss
				// and must be added to either an block or the block with the largest lru
				if (checkSameTag(cacheSets.get(desiredSet), desiredTag)) {
					hits++;
				} else if (insertToEmptyBlock(cacheSets.get(desiredSet), desiredTag)) {
					misses++;
				} else if (getRidOfHighestLRU(cacheSets.get(desiredSet), desiredTag)) {
					misses++;
				}
			}
		}

		return new int[] { hits, misses };

	}

	/**
	 * holds all prints statements for cache info
	 * 
	 * @param sets
	 * @param blockDataBytes
	 * @param setWays
	 */
	private void printStatements(String bestCache, int sets, int blockDataBytes, int setWays, int bestHits,
			int bestMisses) {

		System.out.println("Type of simulator:    " + bestCache);

		b = logBase2(blockDataBytes); // b the number of bits for block offset
		s = logBase2(sets); // s the number of bits for set index
		t = 32 - b - s; // t the number of bits for tag
		int lru = logBase2(setWays); // the number of bits for lru

		// storage bits per block
		int storeageBitsPerBlock = (blockDataBytes * 8) + t + 1 + lru;

		int numOfBlocks = 0;
		// for direct mapped the # of blocks is equal to sets
		if (bestCache.equals("simulateDirectMapped")) {
			numOfBlocks = sets;
		}

		// set associative numOf blocks is found by multiplying sets and setWays
		if (bestCache.equals(" simulateSetAssociative")) {
			numOfBlocks = sets * setWays;
		}

		// fully associative num of blocks is the # of ways
		if (bestCache.equals("simulateFullyAssociative")) {
			numOfBlocks = setWays;
		}

		// total # of storage bits equals the storage bits/block multiplied by the total
		// blocks
		int storageSize = storeageBitsPerBlock * numOfBlocks;

		// Report the various properties of the cache. Reminder: Do not change the
		// messages
		// or printing order. Replace the "fix_me" with a calculation or variable in
		// each case.

		System.out.println("sets: " + sets);
		System.out.println("set ways: " + setWays);
		System.out.println("block data bytes: " + blockDataBytes);
		System.out.println("Number of address bits used as offset bits:        " + b);
		System.out.println("Number of address bits used as row index bits:     " + s); // Should be 0 for fully
																						// associative cache
		System.out.println("Number of address bits used as tag bits:           " + t);
		System.out.println();

		System.out.println("Number of valid bits needed in each cache block:   " + 1);
		System.out.println("Number of tag bits stored in each cache block:     " + t);
		System.out.println("Number of data bits stored in each cache block:    " + (blockDataBytes * 8));
		System.out.println("Number of LRU bits needed in each cache block:     " + lru);
		System.out.println("Total number of storage bits needed in each block: " + storeageBitsPerBlock);
		System.out.println();

		System.out.println("Total number of blocks in the cache:               " + numOfBlocks);
		System.out.println("Total number of storage bits needed for the cache: " + storeageBitsPerBlock*sets*setWays);
		System.out.println();

		// Report the results. Again, Do not change the messages or printing order.
		// Replace the "fix_me" with a calculation or variable in each case.

		System.out.println("Accessing the addresses gives the following results:");
		System.out.println("Total number of hits:   " + bestHits);
		System.out.println("Total number of misses: " + bestMisses);
	}

	/**
	 * This private helper method calculates and returns the set index value using
	 * the number of set index bits and the number of block offset bits. Code was
	 * used from lecture example
	 * 
	 * @param address - an integer representing the address of the information the
	 *                cache is trying to access
	 * @return an integer representing the value of the set index
	 */
	private int getSetIndex(int address) {
		int mask = ~(0xffffffff << s);
		return ((address) >> b) & mask;
	}

	/**
	 * This private helper method calulates and returns the tag value using the
	 * number of set index bits nad block offset bits. The calue is calculated by
	 * shifting the address by the combination of s and b.
	 * 
	 * @param address - an integer representing the address of the information the
	 *                cache is trying to access
	 * @param s       - the number of set index bits
	 * @param b       - the number block offset bits
	 * @return an integer represnting the value of the tag
	 */
	private int getTag(int address, int s, int b) {
		return address >>> (b + s);
	}

	/**
	 * This private helper method that checks if each block in a list (representing
	 * a set) has the same tag as the tag of the address we are searching for in the
	 * cache. if the tag is found then the address was a hit
	 * 
	 * @param set        - a list of blocks representing a set in the cache
	 * @param desiredTag - an int representing the tag of the address
	 * @return - a boolean representing whether a block had the same tag as the
	 *         desiredTag
	 */
	private boolean checkSameTag(List<Block> set, int desiredTag) {
		for (Block b : set) {
			if (b.tag == desiredTag) {
				b.isValid = true;
				b.lru = 0;
				updateLRUs(set, b);
				return true;
			}
		}
		return false;
	}

	/**
	 * A private helper method that checks if there is an empty block inside of a
	 * list (representing a set). if there is an empty block the tag will be
	 * inserted but the address results in a miss
	 * 
	 * @param set        - a list of blocks representing a set in the cache
	 * @param desiredTag - an int representing the tag of the address
	 * @return - a boolean representing whether the tag was inserted into an empty
	 *         block or not
	 */
	private boolean insertToEmptyBlock(List<Block> set, int desiredTag) {
		int blknum = 0;
		for (Block b : set) {
			if (!b.isValid) {
				set.set(blknum, new Block(desiredTag, 0, true));
				updateLRUs(set, set.get(blknum));
				return true;
			}
			blknum++;
		}
		return false;
	}

	/**
	 * A private helper method that searches for the block with the highest lru in a
	 * list (representing a set). if the highest lru is found the tag will be put
	 * into a new block replacing the previous block. reaching this method means
	 * that the address will result in a miss.
	 * 
	 * @param set        - a list of blocks representing a set in the cache
	 * @param desiredTag - an int representing the tag of the address
	 * @return - a boolean representing whether the tag was inserted into the block
	 *         with the highest lru or not
	 */
	private boolean getRidOfHighestLRU(List<Block> set, int desiredTag) {
		int index = 0;
		Block greatestLru = set.get(0);

		for (int j = 1; j < set.size(); j++) {
			if (set.get(j).lru > greatestLru.lru) {
				greatestLru = set.get(j);
				index = j;
			}
		}
		set.set(index, new Block(desiredTag, 0, true));
		updateLRUs(set, set.get(index));
		return true;

	}

	/**
	 * A private helper method that updates the lrus of each block in the desired
	 * set. the block passed in is the block that just had its lru set to 0. all
	 * other block lrus therefore will increase by 1
	 * 
	 * @param set - a list of blocks representing a set in the cache
	 * @param b   - a block representing the block that has just had its lru set to
	 *            0 meaning it is the most recently accessed block.
	 */
	private void updateLRUs(List<Block> set, Block b) {
		for (Block blk : set) {
			if (blk == b) {
				continue;
			} else {
				blk.lru++;
			}
		}
	}

}

// If you want any additional classes, put them here and make sure they are
// non-public.
// Here is an example:
/**
 * A class representing a block inside fo a cache. This block has a tag, lru and
 * boolean for checking whether is is valid or not (aka is it empty/invalid
 * value or not)
 * 
 * @author Judy Ojewia
 * @version Fall 2024
 */
class BBlock {

	// instance variables representing the tag, lru and isValid values
	public int tag;
	public int lru;
	public boolean isValid;

	/**
	 * A constructor representing a block. This block has a tag, lru and boolean for
	 * checking whether is is valid or not (aka is it empty/invalid
	 * 
	 * @param tag     - an int representing the value of the blocks tag
	 * @param lru     - an int representing the lru of the block
	 * @param isValid - a boolean representing if the block is empty/valid or not
	 */
	public BBlock(int tag, int lru, boolean isValid) {
		this.tag = tag;
		this.lru = lru;
		this.isValid = isValid;

	}

}
