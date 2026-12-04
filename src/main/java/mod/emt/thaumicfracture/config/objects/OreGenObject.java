package mod.emt.thaumicfracture.config.objects;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.utils.libs.LibNames;
import net.minecraft.util.math.MathHelper;

import java.util.Arrays;

public class OreGenObject {
    /** A name for this ore vein. Mostly used for debugging. */
    public String name;

    //Ore Blocks that spawn within this ore vein
    /** A list of blocks that make up this ore vein. */
    public WeightedOreObject[] oreBlocks;

    /** A list of blocks that must be registered for this ore vein to spawn. Leaving this blank will always attempt to spawn this ore vein. */
    public BlockObject[] requiredBlocks;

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

    public boolean validate() {
        boolean valid = true;

        if(this.name == null || this.name.isEmpty()) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein. `name` cannot be null or empty.");
            return false;
        }
        if(this.oreBlocks.length == 0) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `oreBlocks` must have at least one entry.", this.name);
            valid = false;
        }
        if(Arrays.stream(this.oreBlocks).mapToInt(ore -> ore.weight).sum() <= 0) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. Total `oreBlocks` weight must be greater than 0", this.name);
            valid = false;
        }
        if(this.minVeins < 0) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `minVeins` must be greater than or equal to 0", this.name);
            this.minVeins = 0;
        }
        if(this.maxVeins <= 0) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `maxVeins must be greater than 0", this.name);
            this.maxVeins = 1;
        }
        if(this.minVeins > this.maxVeins) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `maxVeins` must be greater than or equal to `minVeins`", this.name);
            this.maxVeins = this.minVeins;
        }
        if(this.veinChance <= 0 || this.veinChance > 1.0f) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `veinChance` must be greater than 0 and less than or equal to 1.0", this.name);
            this.veinChance = MathHelper.clamp(this.veinChance, 0.01f, 1.0f);
        }
        if(this.minY <= 0 || this.minY > LibNames.DIMENSION_HEIGHT) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `minY` must be greater than 0 and less than {}", this.name, LibNames.DIMENSION_HEIGHT);
            this.minY = 1;
        }
        if(this.maxY <= 0 || this.maxY > LibNames.DIMENSION_HEIGHT) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `maxY` must be greater than 0 and less than {}", this.name, LibNames.DIMENSION_HEIGHT);
            this.maxY = 1;
        }
        if(this.minY > this.maxY) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `maxY` must be greater than or equal to `minY`", this.name);
            this.maxY = this.minY;
        }
        if(this.minVeinSize <= 0) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `minVeinSize` must be greater than 0", this.name);
            this.minVeinSize = 1;
        }
        if(this.maxVeinSize <= 0) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `maxVeinSize` must be greater than 0", this.name);
            this.maxVeinSize = 1;
        }
        if(this.minVeinSize > this.maxVeinSize) {
            ThaumicFracture.LOGGER.error("Error processing ore generation json for ore vein {}. `maxVeinSize` must be greater than or equal to `minVeinSize`", this.name);
            this.maxVeinSize = this.minVeinSize;
        }
        return valid;
    }
}
