/*
 * Title:        CloudSim Toolkit
 * Description:  CloudSim (Cloud Simulation) Toolkit for Modeling and Simulation of Clouds
 * Licence:      GPL - http://www.gnu.org/copyleft/gpl.html
 *
 * Copyright (c) 2009-2012, The University of Melbourne, Australia
 */

package org.cloudbus.cloudsim;


import java.util.ArrayList;
import java.util.List;

import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author		Anton Beloglazov
 * @author 		Remo Andreoli
 * @since		CloudSim Toolkit 2.0
 */
public class HostDynamicWorkloadTest {

	private static final int ID = 0;
	private static final long STORAGE = Consts.MILLION;
	private static final int RAM = 1024;
	private static final int BW = 10000;
	private static final double MIPS = 1000;

	private HostDynamicWorkload host;
	private List<Pe> peList;

	@BeforeEach
	public void setUp() throws Exception {
		peList = new ArrayList<>();
		peList.add(new Pe(0, new PeProvisionerSimple(MIPS)));
		peList.add(new Pe(1, new PeProvisionerSimple(MIPS)));

		host = new HostDynamicWorkload (
			ID,
			new RamProvisionerSimple(RAM),
			new BwProvisionerSimple(BW),
			STORAGE,
			peList,
			new VmSchedulerTimeShared(peList)
		);
	}

	@Test
	public void testGetUtilizationOfCPU() {
		assertEquals(0, host.getUtilizationOfCpu(), 0);
	}

	@Test
	public void testGetUtilizationOfCPUMips() {
		assertEquals(0, host.getUtilizationOfCpuMips(), 0);
	}

	@Test
	public void testGetUtilizationOfRam() {
		assertEquals(0, host.getUtilizationOfRam(), 0);
	}

	@Test
	public void testGetUtilizationOfBW() {
		assertEquals(0, host.getUtilizationOfBw(), 0);
	}

	@Test
	public void testGetMaxUtilization() {
		Vm vm0 = new Vm(0, 0, MIPS / 2, 1, 0, 0, 0, "", null);
		Vm vm1 = new Vm(1, 0, MIPS / 2, 1, 0, 0, 0, "", null);

		assertTrue(peList.get(0).getPeProvisioner().allocateMipsForGuest(vm0, MIPS / 3));
		assertTrue(peList.get(1).getPeProvisioner().allocateMipsForGuest(vm1, MIPS / 5));

		assertEquals((MIPS / 3) / MIPS, host.getMaxUtilization(), 0.001);
	}

	@Test
	public void testGetMaxUtilizationAmongGuestsPes() {
		Vm vm0 = new Vm(0, 0, MIPS / 2, 1, 0, 0, 0, "", null);
		Vm vm1 = new Vm(1, 0, MIPS / 2, 1, 0, 0, 0, "", null);

		assertTrue(peList.get(0).getPeProvisioner().allocateMipsForGuest(vm0, MIPS / 3));
		assertTrue(peList.get(1).getPeProvisioner().allocateMipsForGuest(vm1, MIPS / 5));

		assertEquals((MIPS / 3) / MIPS, host.getMaxUtilizationAmongGuestsPes(vm0), 0.001);
		assertEquals((MIPS / 5) / MIPS, host.getMaxUtilizationAmongGuestsPes(vm1), 0.001);
	}

	/**
	 * Regression test: a plain VM (one that hosts no containers) whose cloudlet still
	 * requests MIPS must not be reported as completed. In 7.0/7.0.1, getCompletedVms()
	 * also removed every VM with zero nested guests, so all VMs of the PlanetLab power
	 * examples were deallocated after the first scheduling interval and the 24 h
	 * simulation stopped at about 600 s.
	 */
	@Test
	public void testGetCompletedVmsKeepsRunningVmWithoutContainers() {
		Vm vm = new Vm(0, 0, MIPS, 1, 0, 0, 0, "", new CloudletSchedulerDynamicWorkload(MIPS, 1));
		assertTrue(host.guestCreate(vm));
		vm.setBeingInstantiated(false); // requested MIPS now come from the cloudlet

		Cloudlet cloudlet = new Cloudlet(0, 1_000_000, 1, 0, 0,
				new UtilizationModelFull(), new UtilizationModelNull(), new UtilizationModelNull());
		cloudlet.setResourceParameter(0, 0, 0);
		vm.getCloudletScheduler().cloudletSubmit(cloudlet, 0);

		assertEquals(0, vm.getNumberOfGuests());
		assertTrue(vm.getCurrentRequestedTotalMips() > 0);
		assertTrue(host.getCompletedVms().isEmpty());
	}

	@Test
	public void testGetCompletedVmsReturnsIdleVmOnce() {
		Vm vm = new Vm(0, 0, MIPS, 1, 0, 0, 0, "", new CloudletSchedulerDynamicWorkload(MIPS, 1));
		assertTrue(host.guestCreate(vm));
		vm.setBeingInstantiated(false); // no cloudlet, so no requested MIPS

		assertEquals(0, vm.getCurrentRequestedTotalMips(), 0);
		assertEquals(List.of(vm), host.getCompletedVms());
	}

	@Test
	public void testGetVmsWithoutContainers() {
		Vm vm = new Vm(0, 0, MIPS, 1, 0, 0, 0, "", new CloudletSchedulerDynamicWorkload(MIPS, 1));
		assertTrue(host.guestCreate(vm));

		assertEquals(List.of(vm), host.getVmsWithoutContainers());
	}

}
