package mod.emt.thaumicfracture.config.objects;

public class MaterialCopyObject {
    /** The block type. This will be appended to the full name. (e.g. "copper" = "void_ore_copper") */
    public String type;
    /** An array of mod ids. Any loaded mod from this list, will load the associated block. */
    public String[] modIds;
    /** A list of materials to copy if found. */
    public BlockObject[] copiedMaterials;
    /** A list of ore dictionaries that will be registered to this block. */
    public String[] oreDicts;
}
