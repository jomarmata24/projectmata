import Foundation
import LocalAuthentication

@objc(BiometricsPlugin)
class BiometricsPlugin: NSObject {

    @objc(BiometricsPluginIsAvailable)
    class IsAvailable: NSObject {
        @objc
        func execute(_ parameters: [String: Any]) -> [String: Any] {
            let context = LAContext()
            var error: NSError?

            let available = context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error)

            return [
                "success": true,
                "available": available,
                "status": available ? "available" : "unavailable"
            ]
        }
    }

    @objc(BiometricsPluginGetTypes)
    class GetTypes: NSObject {
        @objc
        func execute(_ parameters: [String: Any]) -> [String: Any] {
            let context = LAContext()
            var error: NSError?
            let available = context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error)

            var types: [String] = []

            if available {
                switch context.biometryType {
                case .faceID:
                    types.append("faceid")
                case .touchID:
                    types.append("touchid")
                default:
                    types.append("biometric")
                }
            }

            return [
                "success": true,
                "available": available,
                "types": types
            ]
        }
    }

    @objc(BiometricsPluginAuthenticate)
    class Authenticate: NSObject {
        @objc
        func execute(_ parameters: [String: Any]) -> [String: Any] {
            let context = LAContext()
            var error: NSError?

            let reason = (parameters["reason"] as? String) ?? "Authenticate to continue"

            guard context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &error) else {
                return [
                    "success": false,
                    "authenticated": false,
                    "message": error?.localizedDescription ?? "Biometric authentication is not available."
                ]
            }

            let semaphore = DispatchSemaphore(value: 0)
            var response: [String: Any] = [
                "success": false,
                "authenticated": false,
                "message": "Authentication failed."
            ]

            context.evaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, localizedReason: reason) { success, authError in
                response = [
                    "success": success,
                    "authenticated": success,
                    "message": success ? "Authentication successful." : (authError?.localizedDescription ?? "Authentication failed.")
                ]
                semaphore.signal()
            }

            semaphore.wait()
            return response
        }
    }
}