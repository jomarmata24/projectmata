import Foundation
import CoreMotion
import UIKit

public final class DeviceSensorsPlugin: NSObject {
    private let motionManager = CMMotionManager()

    public override init() {
        super.init()
    }

    public func requestMotionPermission() -> [String: Any] {
        if motionManager.isDeviceMotionAvailable {
            motionManager.startDeviceMotionUpdates()
            motionManager.stopDeviceMotionUpdates()
        }

        return [
            "granted": true,
            "message": "Motion access requested."
        ]
    }

    public func isProximityAvailable() -> [String: Any] {
        let device = UIDevice.current
        let originalState = device.isProximityMonitoringEnabled
        device.isProximityMonitoringEnabled = true
        let available = device.isProximityMonitoringEnabled
        device.isProximityMonitoringEnabled = originalState

        return [
            "success": true,
            "available": available,
            "message": available ? "Proximity sensor available" : "Proximity sensor unavailable"
        ]
    }

    public func getSnapshot() -> [String: Any] {
        let device = UIDevice.current
        let originalProximityState = device.isProximityMonitoringEnabled
        device.isProximityMonitoringEnabled = true
        let proximityAvailable = device.isProximityMonitoringEnabled
        let proximityNear = proximityAvailable ? device.proximityState : false
        device.isProximityMonitoringEnabled = originalProximityState

        let deviceMotion = motionManager.deviceMotion
        let userAcceleration = deviceMotion?.userAcceleration
        let rotationRate = deviceMotion?.rotationRate

        let accelX = userAcceleration?.x ?? 0
        let accelY = userAcceleration?.y ?? 0
        let accelZ = userAcceleration?.z ?? 0
        let gyroX = rotationRate?.x ?? 0
        let gyroY = rotationRate?.y ?? 0
        let gyroZ = rotationRate?.z ?? 0

        let accelerometerMagnitude = sqrt((accelX * accelX) + (accelY * accelY) + (accelZ * accelZ))
        let gyroscopeMagnitude = sqrt((gyroX * gyroX) + (gyroY * gyroY) + (gyroZ * gyroZ))
        let moving = accelerometerMagnitude > 0.04 || gyroscopeMagnitude > 0.08

        return [
            "success": true,
            "moving": moving,
            "accelerometer_magnitude": accelerometerMagnitude,
            "gyroscope_magnitude": gyroscopeMagnitude,
            "proximity_available": proximityAvailable,
            "proximity_distance": NSNull(),
            "proximity_near": proximityNear,
            "timestamp": Date().timeIntervalSince1970
        ]
    }
}
