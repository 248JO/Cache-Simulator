package A10;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * This class is a cache simulator -- it allows a user to select a cache
 * architecture and input a list of memory addresses. The simulator will
 * simulate accessing the memory addresses given. The program will keep track of
 * the hits and misses. Results will be output to the user.
 * 
 * See Canvas for more details.
 * 
 * @author Peter Jensen (starting code)
 * @author Daniel Kopta (updated starting code)
 * @author Judy Ojewia
 * @version Fall 2024
 */
public class CacheCostCalculator {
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
	 */
	public static void main(String[] args) {
		// Working in main is not great. Instead, let's just create an object
		// and use the run method below to do all the work. This way, we can
		// create fields and helper methods without them having to be static. :)
		// (The work really begins in 'run', below.)

		new CacheCostCalculator().run();
	}

	/**
	 * Empty constructor -- feel free to add code if needed.
	 */
	public CacheCostCalculator() {
	}

	/**
	 * Gathers input, runs the simulation, and produces output.
	 */
	public void run() {
		// Scan keyboard input from the console.

		Scanner userInput = new Scanner(System.in);

		// Determine which cache architecture is to be used.
		// Caution: Do not change!!! My autograder will expect these
		// exact prompts / responses.

		System.out.println("Cache simulator CS 3810");
		System.out.println("  (D)irect-mapped");
		System.out.println("  (S)et associative");
		System.out.println("  (F)ully associative");
		System.out.print("Enter a letter to select a cache and press enter: ");

		String choice = userInput.next(); // Get the first 'word' typed by the user.
		choice = choice.toUpperCase(); // Make it uppercase for consistency.

		boolean simulateDirectMapped = choice.startsWith("D");
		boolean simulateSetAssociative = choice.startsWith("S");
		boolean simulateFullyAssociative = choice.startsWith("F");

		// Each cache type has different customizations. Get these inputs from the user.
		// Note: All these variables are not needed. You may rename them, but you
		// MUST NOT CHANGE THE ORDER OF INPUTS. The autograder will give the inputs
		// in the order coded below.

		int blockDataBytes = 0;
		int sets = 0;
		int setWays = 0;

		// In all caches, we need to know how many data bytes are cached in each block.
		// Note that we are counting on this being a power of two. (required)

		System.out.println();
		System.out.print("How many data bytes will be in each cache block? ");
		blockDataBytes = userInput.nextInt(); // Must be a power of two

		// Each cache will require different parameters...

		if (simulateDirectMapped || simulateSetAssociative) {
			setWays = 1;
			System.out.print("How many sets will there be? ");
			sets = userInput.nextInt(); // Must be a power of two
		}
		if (simulateSetAssociative) {
			System.out.print("How many 'ways' will there be for each set? ");
			setWays = userInput.nextInt(); // Any positive integer is OK
		}
		if (simulateFullyAssociative) {
			sets = 1;
			System.out.print("How many blocks will be in this fully associative cache? ");
			setWays = userInput.nextInt(); // Any positive integer is OK
		}

		// The last step is to gather the addresses. We will allow an unlimited number
		// of addresses.
		// Each address represents a memory request (a read from memory).

		List<Integer> addressList = new ArrayList<Integer>(); // Some students may prefer a list.
		int[] addresses; // Some students may prefer an array.

		System.out.println("Enter a whitespace-separated list of addresses, type 'done' followed by enter at the end:");
		
		while (userInput.hasNextInt())
			addressList.add(userInput.nextInt());

		userInput.close();

		// The input was gathered in a list. Make an array from it. Students may use the
		// array and/or the list
		// for their own purposes.

		addresses = new int[addressList.size()];
		for (int i = 0; i < addressList.size(); i++)
			addresses[i] = addressList.get(i);

		// Done gathering inputs. Simulation code should be added below.

		// Step #1 - students should complete a few computations and update the output
		// statements below. Do not change the text, only add integer answers to the
		// output. (No floating point results.)

		/* Your work here. */

		b = logBase2(blockDataBytes); // b the number of bits for block offset
		s = logBase2(sets); // s the number of bits for set index
		t = 32 - b - s; // t the number of bits for tag
		int lru = logBase2(setWays); // the number of bits for lru

		// storage bits per block is found by multiplying the block data bytes by 8 and
		// adding the
		// value to the amount of lru bits needed, one for the valid bit needed, and the
		// amount of tag bits
		int storeageBitsPerBlock = (blockDataBytes * 8) + t + 1 + lru;

		int numOfBlocks = 0;
		// for direct mapped the # of blocks is equal to sets
		if (simulateDirectMapped) {
			numOfBlocks = sets;
		}

		// set associative numOf blocks is found by multiplying sets and setWays
		if (simulateSetAssociative) {
			numOfBlocks = sets * setWays;
		}

		// fully associative num of blocks is the # of ways
		if (simulateFullyAssociative) {
			numOfBlocks = setWays;
		}

		// total # of storage bits equals the storage bits/block multiplied by the total
		// blocks
		int storageSize = storeageBitsPerBlock * numOfBlocks;

		// Report the various properties of the cache. Reminder: Do not change the
		// messages
		// or printing order. Replace the "fix_me" with a calculation or variable in
		// each case.

		System.out.println();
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
		System.out.println("Total number of storage bits needed for the cache: " + storageSize);
		System.out.println();

		// Simulate the cache. This step is entirely up to students. Remember:
		// Simulate memory requests using the addresses in the given order. Do not sort
		// or otherwise alter the order or number of the addresses.

		/* Your work here. */

		int hits = 0;
		int misses = 0;

		if (simulateDirectMapped) {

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

		if (simulateSetAssociative) {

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

		if (simulateFullyAssociative) {

			// cache creation a list of blocks which is the # of ways values are initially
			// set and changed as addresses are processed
			List<Block> cacheBlocks = new ArrayList<Block>();
			for (int i = 0; i < setWays; i++) {
				cacheBlocks.add(new Block(-1000, 0, false));
			}

			// for each address
			for (Integer n : addressList) {

				// calculate desired tag
				int desiredTag = getTag(n, s, b);

				// check if a block has the tag of the address it not the value is a miss and
				// must be added to an empty block or if all blocks are full to the block with
				// the largest lru
				if (checkSameTag(cacheBlocks, desiredTag)) {
					hits++;
				} else if (insertToEmptyBlock(cacheBlocks, desiredTag)) {
					misses++;
				} else if (getRidOfHighestLRU(cacheBlocks, desiredTag)) {
					misses++;
				}

			}
		}

		// Report the results. Again, Do not change the messages or printing order.
		// Replace the "fix_me" with a calculation or variable in each case.

		System.out.println("Accessing the addresses gives the following results:");
		System.out.println("Total number of hits:   " + hits);
		System.out.println("Total number of misses: " + misses);

		// Done -- end of run method.
	}

	// This is a great place for additional helper methods. Add any you like.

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

// If you want any additional classes, put them here and make sure they are non-public.
// Here is an example:
/**
 * A class representing a block inside fo a cache. This block has a tag, lru and
 * boolean for checking whether is is valid or not (aka is it empty/invalid
 * value or not)
 * 
 * @author Judy Ojewia
 * @version Fall 2024
 */
class Block {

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
	public Block(int tag, int lru, boolean isValid) {
		this.tag = tag;
		this.lru = lru;
		this.isValid = isValid;

	}

}
