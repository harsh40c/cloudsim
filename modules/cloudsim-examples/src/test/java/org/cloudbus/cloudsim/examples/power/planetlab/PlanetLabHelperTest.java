package org.cloudbus.cloudsim.examples.power.planetlab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import org.cloudbus.cloudsim.Cloudlet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Cloudlet (and so VM) i must get the i-th trace file in name order, whatever order the
 * file system lists the files in. Otherwise the same example gives different results on
 * different machines.
 */
public class PlanetLabHelperTest {

	@TempDir
	Path workload;

	private void writeTrace(String name, int utilizationPercent) throws IOException {
		Files.write(workload.resolve(name),
				Collections.nCopies(288, Integer.toString(utilizationPercent)));
	}

	@Test
	public void testTracesAreAssignedInNameOrder() throws Exception {
		// Created out of order; "Z" sorts before lower-case letters in String order.
		writeTrace("c_trace", 30);
		writeTrace("a_trace", 10);
		writeTrace("Z_trace", 90);
		writeTrace("b_trace", 20);

		List<Cloudlet> cloudlets = PlanetLabHelper.createCloudletListPlanetLab(0, workload.toString());

		double[] expected = {0.90, 0.10, 0.20, 0.30};
		assertEquals(expected.length, cloudlets.size());
		for (int i = 0; i < expected.length; i++) {
			assertEquals(i, cloudlets.get(i).getGuestId());
			assertEquals(expected[i], cloudlets.get(i).getUtilizationOfCpu(0), 1e-9);
		}
	}

	@Test
	public void testMissingFolderGivesClearError() {
		assertThrows(FileNotFoundException.class, () -> PlanetLabHelper.createCloudletListPlanetLab(
				0, workload.resolve("missing").toString()));
	}
}
