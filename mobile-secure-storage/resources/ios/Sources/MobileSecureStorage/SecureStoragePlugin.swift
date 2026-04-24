import Foundation
import Security

public final class SecureStoragePlugin: NSObject {
    private let service = "projectmata_secure_storage"

    private func baseQuery(for key: String) -> [String: Any] {
        return [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: key
        ]
    }

    public func setItem(key: String, value: String) -> [String: Any] {
        let trimmedKey = key.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedKey.isEmpty else {
            return [
                "success": false,
                "message": "The key is required."
            ]
        }

        guard let data = value.data(using: .utf8) else {
            return [
                "success": false,
                "message": "Value encoding failed."
            ]
        }

        var query = baseQuery(for: trimmedKey)
        SecItemDelete(query as CFDictionary)
        query[kSecValueData as String] = data
        query[kSecAttrAccessible as String] = kSecAttrAccessibleWhenUnlocked

        let status = SecItemAdd(query as CFDictionary, nil)

        guard status == errSecSuccess else {
            return [
                "success": false,
                "message": "Failed to store value. Keychain status: \(status)"
            ]
        }

        return [
            "success": true,
            "message": "Value stored successfully.",
            "key": trimmedKey
        ]
    }

    public func getItem(key: String) -> [String: Any] {
        let trimmedKey = key.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedKey.isEmpty else {
            return [
                "success": false,
                "message": "The key is required."
            ]
        }

        var query = baseQuery(for: trimmedKey)
        query[kSecReturnData as String] = true
        query[kSecMatchLimit as String] = kSecMatchLimitOne

        var item: CFTypeRef?
        let status = SecItemCopyMatching(query as CFDictionary, &item)

        if status == errSecItemNotFound {
            return [
                "success": true,
                "key": trimmedKey,
                "value": "",
                "found": false
            ]
        }

        guard status == errSecSuccess,
              let data = item as? Data,
              let value = String(data: data, encoding: .utf8) else {
            return [
                "success": false,
                "message": "Failed to read value. Keychain status: \(status)"
            ]
        }

        return [
            "success": true,
            "key": trimmedKey,
            "value": value,
            "found": true
        ]
    }

    public func removeItem(key: String) -> [String: Any] {
        let trimmedKey = key.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedKey.isEmpty else {
            return [
                "success": false,
                "message": "The key is required."
            ]
        }

        let status = SecItemDelete(baseQuery(for: trimmedKey) as CFDictionary)

        if status != errSecSuccess && status != errSecItemNotFound {
            return [
                "success": false,
                "message": "Failed to remove value. Keychain status: \(status)"
            ]
        }

        return [
            "success": true,
            "message": "Value removed successfully.",
            "key": trimmedKey
        ]
    }

    public func clear() -> [String: Any] {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service
        ]

        let status = SecItemDelete(query as CFDictionary)

        if status != errSecSuccess && status != errSecItemNotFound {
            return [
                "success": false,
                "message": "Failed to clear secure storage. Keychain status: \(status)"
            ]
        }

        return [
            "success": true,
            "message": "Secure storage cleared successfully."
        ]
    }
}
