package mod.emt.thaumicfracture.config.objects;

public class OreGenObject {
    //Ore Blocks that spawn within this ore vein
    /** A list of blocks that make up this ore vein. */
    public WeightedOreObject[] oreBlocks;

    //Ore Vein Settings
    /** The minimum number of checks when attempting to generate an ore vein of this type. */
    public int minVeins;
    /** The maximum number of checks when attempting to generate an ore vein of this type. */
    public int maxVeins;
    /** The percentage chance (between 0 and 1.0) that each attempt will generate an ore vein. */
    public float veinChance;
    /** The minimum Y-level this ore vein can generate. */
    public int minY;
    /** The maximum Y-level this ore vein can generate. */
    public int maxY;
    /** The minimum ore vein size. */
    public int minVeinSize;
    /** The maximum ore vein size. */
    public int maxVeinSize;

    public boolean validateEntry() {
        boolean failed = false;
        if(this.minVeins < 0) {

        }
        if(this.maxVeins < 0) {

        }
        if(this.minVeins > this.maxVeins) {

        }
        if(this.veinChance < 0 || this.veinChance > 1.0f) {

        }
        if(this.minY < 0) {

        }
        if(this.maxY < 0) {

        }
        if(this.minY > this.maxY) {

        }
        if(this.minVeinSize < 0) {

        }
        if(this.maxVeinSize < 0) {

        }
        if(this.minVeinSize > this.maxVeinSize) {

        }
        return !failed;
    }
}
