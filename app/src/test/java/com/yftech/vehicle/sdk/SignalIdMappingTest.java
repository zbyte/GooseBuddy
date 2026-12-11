package com.yftech.vehicle.sdk;

import com.yftech.vehicle.internal.SignalReceiver;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class SignalIdMappingTest {
    private static int signalId(Class<?> listenerClass, String methodName) {
        for (Method method : listenerClass.getDeclaredMethods()) {
            if (method.getName().equals(methodName)) {
                SignalReceiver annotation = method.getAnnotation(SignalReceiver.class);
                assertNotNull(annotation);
                return annotation.signalId();
            }
        }
        throw new AssertionError("Method not found: " + methodName);
    }

    @Test
    public void carInfoSignalsMatchCanInfo() {
        Class<?> listener = CarInfoManager.CarInfoListener.class;

        assertEquals(124, signalId(listener, "onBatteryVoltageChanged"));
        assertEquals(820, signalId(listener, "onParkingBrakeStateChanged"));
        assertEquals(921, signalId(listener, "onTemperatureOfEngineWaterChanged"));
        assertEquals(1536, signalId(listener, "onTotalOdometerAccurateChanged"));
        assertEquals(786, signalId(listener, "onVehicleModeBroadcastChanged"));

        assertEquals(-1, signalId(listener, "onCarReadyIndicatorChanged"));
        assertEquals(-1, signalId(listener, "onPressureOfAtmosphericChanged"));
        assertEquals(-1, signalId(listener, "onPressureOfOilChanged"));
        assertEquals(-1, signalId(listener, "onPressureOfTurbineChanged"));
        assertEquals(-1, signalId(listener, "onTemperatureOfExhaustChanged"));
        assertEquals(-1, signalId(listener, "onTemperatureOfIntakeAirChanged"));
        assertEquals(-1, signalId(listener, "onTemperatureOfTransmissionOilChanged"));
        assertEquals(-1, signalId(listener, "onVehicleStateChanged"));
    }

    @Test
    public void airConditionSignalsMatchCanInfo() {
        Class<?> listener = AirConditionManager.AirConditionListener.class;

        assertEquals(0x484, signalId(listener, "onEnvironmentTemperatureChanged"));
        assertEquals(0x470, signalId(listener, "onDualCircuStChanged"));
        assertEquals(0x472, signalId(listener, "onIonPopReqDisplayChanged"));
        assertEquals(0x475, signalId(listener, "onPM25CleanReqDisplayChanged"));
        assertEquals(0x476, signalId(listener, "onPM25SnsStateChanged"));
        assertEquals(0x478, signalId(listener, "onPM25ValueStateChanged"));
        assertEquals(0x471, signalId(listener, "onRearACFreezenStateStateChanged"));
        assertEquals(0x473, signalId(listener, "onSceneDisplayStateChanged"));
    }

    @Test
    public void carIcmSignalsMatchCanInfo() {
        Class<?> listener = CarIcmManager.CarIcmListener.class;

        assertEquals(1548, signalId(listener, "onTripAChanged"));
        assertEquals(1545, signalId(listener, "onTripBChanged"));
        assertEquals(1544, signalId(listener, "onFuelAverageConsumedChanged"));
        assertEquals(1537, signalId(listener, "onFuelAvgConsumeTempChanged"));
        assertEquals(1551, signalId(listener, "onVehAverageSpdChanged"));
        assertEquals(1539, signalId(listener, "onVehRunningTimeChanged"));
        assertEquals(1541, signalId(listener, "onFuelInsConsumedChanged"));
        assertEquals(1559, signalId(listener, "onAirbagLampFaultStateChanged"));
        assertEquals(1552, signalId(listener, "onBFLWarningChanged"));
        assertEquals(1557, signalId(listener, "onChargingStateChanged"));
        assertEquals(1554, signalId(listener, "onOilPressureStateChanged"));
        assertEquals(1560, signalId(listener, "onVehicleBrakeStateChanged"));
        assertEquals(1556, signalId(listener, "onWFLWarningChanged"));
    }

    @Test
    public void carTireSignalsMatchCanInfo() {
        Class<?> listener = CarTireManager.CarTireListener.class;

        assertEquals(1208, signalId(listener, "onTyrePressureFLChanged"));
        assertEquals(1207, signalId(listener, "onTyrePressureFRChanged"));
        assertEquals(1206, signalId(listener, "onTyrePressureRLChanged"));
        assertEquals(1205, signalId(listener, "onTyrePressureRRChanged"));
        assertEquals(1204, signalId(listener, "onTyreTemperatureFLChanged"));
        assertEquals(1203, signalId(listener, "onTyreTemperatureFRChanged"));
        assertEquals(1202, signalId(listener, "onTyreTemperatureRLChanged"));
        assertEquals(1201, signalId(listener, "onTyreTemperatureRRChanged"));
    }

    @Test
    public void unsupportedAirConditionSignalsAreDisabled() {
        Class<?> listener = AirConditionManager.AirConditionListener.class;

        assertEquals(-1, signalId(listener, "onFrontDefrostStateChanged"));
        assertEquals(-1, signalId(listener, "onOneBtnVentlaionStateChanged"));
        assertEquals(-1, signalId(listener, "onBatCoolStateChanged"));
        assertEquals(-1, signalId(listener, "onBatFhWorkStateChanged"));
        assertEquals(-1, signalId(listener, "onBatPtcWorkStateChanged"));
        assertEquals(-1, signalId(listener, "onCupholderAutoModeChanged"));
        assertEquals(-1, signalId(listener, "onCupholderHeatCoolModeChanged"));
    }
}
