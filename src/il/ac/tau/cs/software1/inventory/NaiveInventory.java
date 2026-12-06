package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] collectibles = null;
	private int stored = 0;

	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored

	public NaiveInventory() {
		// Reserve memory when used
		collectibles = new Collectible[INITIAL_CAPACITY];
	}

	/**
	 * @pre this.collectibles != null
	 * @post this.collectibles.length = 2 * prev(this.collectibles).length &&
	 * 		for every i in {0, ..., prev(this.collectibles).length},
	 * 			this.collectibles[i] equals prev(this.collectibles)[i]
	**/
	private void expandCollectibles() {
		Collectible[] newArray = new Collectible[2 * collectibles.length];

		for (int i = 0; i < collectibles.length; i++) {
			newArray[i] = collectibles[i];
		}

		collectibles = newArray;
	}

	@Override
	public void collect(Collectible collectible) {
		if (stored == collectibles.length) {
			expandCollectibles();
		}
		collectibles[stored++] = collectible;
	}

	@Override
	public float getTotalWeight() {
		float total = 0.f;
		for (int i = 0; i < stored; i++) {
			total += collectibles[i].getWeight();
		}
		return total;
	}

	@Override
	public int getCurrentCount() {
		return stored;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return collectibles;
	}
}
