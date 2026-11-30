package com.cowhat;

/** Duck interface added to LivingEntityRenderState: flags set from the worn head item's name. */
public interface CowHatState {
    boolean cowhat$isCowHat();
    void cowhat$setCowHat(boolean value);

    /** The matching {@link CowHatTextures.Entry}, or null if no custom texture rule matched. */
    CowHatTextures.Entry cowhat$getCustomTexture();
    void cowhat$setCustomTexture(CowHatTextures.Entry entry);

    /** True if this entity is on the cat-ears allowlist ({@link CatEars}). */
    boolean cowhat$hasCatEars();
    void cowhat$setCatEars(boolean value);

    /** True if this entity is on the bear allowlist ({@link Bear}) AND wearing a "cow"-named item. */
    boolean cowhat$hasBear();
    void cowhat$setBear(boolean value);

    /**
     * True if this entity is wearing a "Crown of Avarice"-named item AND the client-wide
     * {@code /hatrix} setting to hide it is on. Unlike the other flags, this isn't gated by any
     * allowlist — it's a personal display preference the viewer applies to any wearer.
     */
    boolean cowhat$hasCrownOfAvarice();
    void cowhat$setCrownOfAvarice(boolean value);

    /**
     * True if this wearer is on {@link DeificSpade}'s allowlist AND {@code /hatrix spade} is
     * on. Doesn't depend on what's actually held — the item-name check happens where the held
     * item is directly available, in {@code PlayerItemInHandLayerMixin}.
     */
    boolean cowhat$canReplaceSpade();
    void cowhat$setCanReplaceSpade(boolean value);
}
