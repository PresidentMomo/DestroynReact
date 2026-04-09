package com.petrolpark.destroy.chemistry.legacy.index.genericreaction;

import com.petrolpark.destroy.Destroy;
import com.petrolpark.destroy.chemistry.legacy.*;
import com.petrolpark.destroy.chemistry.legacy.LegacyBond.BondType;
import com.petrolpark.destroy.chemistry.legacy.genericreaction.GenericReactant;
import com.petrolpark.destroy.chemistry.legacy.genericreaction.SingleGroupGenericReaction;
import com.petrolpark.destroy.chemistry.legacy.index.DestroyGroupTypes;
import com.petrolpark.destroy.chemistry.legacy.index.DestroyMolecules;
import com.petrolpark.destroy.chemistry.legacy.index.group.CarbonylGroup;

import java.util.List;

public class FischerReaction extends SingleGroupGenericReaction<CarbonylGroup> {

    public FischerReaction() {
        super(Destroy.asResource("fischer_reaction"), DestroyGroupTypes.CARBONYL);
    };

    @Override
    public boolean isPossibleIn(ReadOnlyMixture mixture) {
        return mixture.getConcentrationOf(DestroyMolecules.PROTON) > 0f && mixture.getConcentrationOf(DestroyMolecules.PROTON) > 0f; // TODO check for actual oxidant once Magic Oxidant is removed
    };

    @Override
    public LegacyReaction generateReaction(GenericReactant<CarbonylGroup> reactant) {
        CarbonylGroup carbonyl = reactant.getGroup();
        if (carbonyl.isKetone) return null;
        LegacyMolecularStructure structure = reactant.getMolecule().shallowCopyStructure();
        List<LegacyAtom> carbon = structure.moveTo(carbonyl.carbon).getBondedAtomsOfElement(LegacyElement.CARBON);
        if (carbon.isEmpty()) return null;
        List<LegacyAtom> secondaryCarbon = structure.moveTo();
        if (hydrogens.isEmpty()) return null; // This should never be the case
        structure.remove(hydrogens.get(0))
            .addGroup(LegacyMolecularStructure.alcohol());
        return reactionBuilder()
            .addReactant(reactant.getMolecule(), 3, 1)
            .addReactant(DestroyMolecules.DICHROMATE)
            .addReactant(DestroyMolecules.PROTON, 8, 1)
            .activationEnergy(50f)
            .addProduct(moleculeBuilder().structure(structure).build())
            .addProduct(DestroyMolecules.CHROMIUM_III, 2)
            .addProduct(DestroyMolecules.WATER, 4)
            .build();
    };

    @Override
    public LegacyReaction generateExampleReaction() {
        LegacyAtom carbon = new LegacyAtom(LegacyElement.CARBON);
        LegacyAtom oxygen = new LegacyAtom(LegacyElement.OXYGEN);
        LegacyAtom rGroup = new LegacyAtom(LegacyElement.R_GROUP);
        rGroup.rGroupNumber = 1;
        LegacySpecies exampleMolecule = moleculeBuilder().structure(
            new LegacyMolecularStructure(carbon)
            .addAtom(rGroup)
            .addAtom(oxygen, BondType.DOUBLE)
            .addAtom(LegacyElement.HYDROGEN)
        ).build();
        return generateReaction(new GenericReactant<>(exampleMolecule, new CarbonylGroup(carbon, oxygen, false)));
    };
    
};
