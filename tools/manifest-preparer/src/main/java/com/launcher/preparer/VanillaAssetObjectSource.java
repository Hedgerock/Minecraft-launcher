package com.launcher.preparer;

import com.launcher.preparer.model.VanillaAssetObject;
import com.launcher.preparer.source.OpenedVanillaResource;

import java.io.IOException;

public interface VanillaAssetObjectSource {

    OpenedVanillaResource open(VanillaAssetObject object) throws IOException;
}
