# Accounts Manager Team - Code Review Report

**Date:** July 16, 2025  
**Project:** Personal Finance Manager (PFM)  
**Team:** Accounts Manager Team  
**Team Lead:** Jeremias Batista  
**Team Members:** Isaac Amos, Munif Wahid, MD Hasan  
**Reviewer:** Karl (Test Team Lead)  
**Review Type:** Code Quality Assessment and Security Analysis

---

## Executive Summary

The Accounts Manager team has delivered a comprehensive user authentication and account management system. The implementation demonstrates solid understanding of security principles and user experience design. The code is generally well-structured with good separation of concerns, though there are some areas that need attention for security hardening and code consistency.

**Overall Assessment:** 7.5/10 - Good Implementation with Security and Consistency Improvements Needed

---

## Files Reviewed

1. **AccountManager.java** - Main account management and authentication
2. **User.java** - User data structure with security features
3. Integration with validation and storage systems

---

## Strengths ✅

### 1. **Good Security Foundation**
- Password hashing using `hashCode()` for basic obfuscation
- Security question/answer system for password recovery
- User data persistence with CSV storage
- Account deletion with data cleanup

### 2. **Comprehensive Account Management**
```java
// Good singleton pattern implementation
public static AccountManager getInstance(Scanner input) {
    if (accountManager == null) {
        accountManager = new AccountManager(input);
    }
    return accountManager;
}
```

### 3. **User Experience Design**
- Clear prompts and error messages
- Account creation cancellation feature (type 'e' to exit)
- Comprehensive help and validation feedback
- Good password recovery options

### 4. **Data Persistence**
- CSV-based user storage system
- Corrupted data handling and recovery
- Account validation during load
- Proper file I/O management

### 5. **Integration Excellence**
- Clean integration with ValidationManager
- Proper coordination with Storage team for data deletion
- Good interface design for Integration team

---

## Critical Issues (Must Fix)

### 🔴 Issue #ACC-001: Weak Password Security
**File:** `AccountManager.java`, `User.java`  
**Severity:** Critical  

**Current Implementation:**
```java
int hashedPassword = password.hashCode();
```

**Problems:**
- `hashCode()` is NOT a cryptographic hash function
- Provides no real security - easily reversible
- Same passwords will always have same hash (no salt)
- Vulnerable to rainbow table attacks

**Recommended Fix:**
```java
import java.security.MessageDigest;
import java.security.SecureRandom;

// Use proper password hashing
private String hashPassword(String password, byte[] salt) {
    try {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        byte[] hashedPassword = md.digest(password.getBytes("UTF-8"));
        
        // Convert to hex string
        StringBuilder sb = new StringBuilder();
        for (byte b : hashedPassword) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    } catch (Exception e) {
        throw new RuntimeException("Password hashing failed", e);
    }
}
```

### 🔴 Issue #ACC-002: Duplicate Password Change Methods
**File:** `AccountManager.java`, lines 182-259  
**Severity:** High  

**Problem:** Two nearly identical `changePassword()` methods exist with different signatures

**Impact:** Code duplication, maintenance burden, potential inconsistencies

**Recommended Fix:** Remove duplicate method and standardize on one implementation

---

## Major Issues (Should Fix)

### 🟡 Issue #ACC-003: Inconsistent Error Handling
**Files:** `AccountManager.java`  
**Severity:** Medium  

**Problems:**
- Some methods print errors directly
- Others return boolean without explanation
- Inconsistent user feedback patterns

**Example Issues:**
```java
// Inconsistent - sometimes prints, sometimes just returns false
if (!ValidationManager.isValidUsername(username)) {
    System.out.println("Invalid username. Please try again");
    // Should this continue or return?
}
```

### 🟡 Issue #ACC-004: File Corruption Handling
**File:** `AccountManager.java`, lines 247-290  
**Severity:** Medium  

**Current State:** Basic corruption detection but continues with corrupted data
**Recommendation:** Implement backup/recovery system or fail-safe mode

### 🟡 Issue #ACC-005: Input Validation Gaps
**Files:** `AccountManager.java`  
**Severity:** Medium  

**Missing Validations:**
- No maximum attempt limits for login
- No account lockout mechanisms
- Limited input sanitization

---

## Code Quality Analysis

### Security Assessment: 4/10 ⚠️
- **Major Weakness:** Inadequate password hashing
- **Strength:** Basic validation integration
- **Missing:** Salt generation, proper encryption
- **Risk Level:** High - Passwords easily compromised

### Code Organization: 8/10 ✅
- Good separation of concerns
- Clean method structure
- Appropriate use of helper methods
- Proper singleton pattern implementation

### User Experience: 8/10 ✅
- Clear prompts and feedback
- Good error messages
- Intuitive navigation
- Helpful validation guidance

### Integration Quality: 9/10 ✅
- Excellent integration with ValidationManager
- Clean interfaces with other teams
- Good data flow management

---

## Functional Requirements Compliance

| Requirement | Status | Comments |
|-------------|--------|----------|
| User account creation | ✅ Complete | Well implemented |
| Username/password authentication | ⚠️ Partial | Weak password security |
| Secret question/answer | ✅ Complete | Good implementation |
| Password change functionality | ⚠️ Partial | Duplicate methods |
| Account deletion | ✅ Complete | Good integration with storage |
| Data persistence | ✅ Complete | CSV storage works well |
| Input validation | ✅ Complete | Good use of ValidationManager |

**Compliance Score: 80%**

---

## Security Detailed Analysis

### Current Security Measures ✅
1. **Password obfuscation** (basic)
2. **Security question system**
3. **Input validation integration**
4. **Account deletion with data cleanup**

### Critical Security Gaps ❌
1. **Weak password hashing** - Major vulnerability
2. **No password salt** - Rainbow table vulnerable
3. **No account lockout** - Brute force vulnerable
4. **No session management** - Basic authentication only

### Recommended Security Enhancements
```java
// Implement proper security measures
public class SecurityManager {
    private static final int MAX_LOGIN_ATTEMPTS = 3;
    private static final int LOCKOUT_TIME_MINUTES = 15;
    
    // Use proper password hashing with salt
    // Implement account lockout mechanisms
    // Add session management
    // Include audit logging
}
```

---

## Team Performance Assessment

### Leadership Quality ✅
**Jeremias Batista (Team Lead):**
- Good overall architecture design
- Effective team coordination
- Need to address security concerns

### Team Collaboration ⚠️
**Isaac Amos, Munif Wahid, MD Hasan:**
- Good individual contributions
- Some code duplication suggests coordination issues
- Need better code review process

---

## Code Examples - Issues and Fixes

### Issue: Weak Password Security ❌
```java
// Current - INSECURE
int hashedPassword = password.hashCode();

// Recommended - SECURE
public class PasswordSecurity {
    public static String hashPassword(String password) {
        byte[] salt = generateSalt();
        return hashWithSalt(password, salt);
    }
    
    private static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }
}
```

### Issue: Duplicate Methods ❌
```java
// Remove one of these duplicate changePassword methods
public void changePassword(User user) { /* implementation 1 */ }
public void changePassword(User user, Scanner userInput) { /* implementation 2 */ }

// Keep one, well-designed version
public void changePassword(User user) { 
    // Single, comprehensive implementation
}
```

---

## Integration Analysis

### Successful Integration Points ✅
- **With Validation Team:** Excellent use of ValidationManager
- **With Storage Team:** Good user data folder coordination
- **With Integration Team:** Clean authentication interface

### Integration Quality ✅
- Clean, well-defined interfaces
- Minimal coupling
- Good error boundary handling
- Proper data flow management

---

## Recommendations by Priority

### Critical (Must Fix Before Release)
1. **Implement proper password hashing** - Security vulnerability
2. **Remove duplicate changePassword methods** - Code quality
3. **Add input validation for edge cases** - Security hardening

### High Priority (Should Fix)
1. **Standardize error handling** - User experience
2. **Add account lockout mechanisms** - Security
3. **Implement session management** - Security

### Medium Priority (Nice to Have)
1. **Add audit logging** - Security monitoring
2. **Implement password strength requirements** - Enhanced security
3. **Add backup/recovery for corrupted data** - Reliability

---

## Testing Recommendations

### Security Testing Required ⚠️
1. **Password security testing**
   - Attempt to reverse hash values
   - Test with common passwords
   - Verify salt uniqueness

2. **Account management testing**
   - Test duplicate username handling
   - Test corrupted file recovery
   - Test deletion cleanup

3. **Input validation testing**
   - Test edge cases and boundary conditions
   - Test malicious input handling
   - Test very long inputs

### User Experience Testing
1. **Account creation workflow**
2. **Password recovery process**
3. **Error message clarity**
4. **Account deletion confirmation**

---

## Immediate Action Items

### For Security (Critical)
```java
// TODO: Replace hashCode() with proper cryptographic hashing
// TODO: Implement salt generation and storage
// TODO: Add maximum login attempts
// TODO: Implement secure session management
```

### For Code Quality (High)
```java
// TODO: Remove duplicate changePassword method
// TODO: Standardize error handling patterns
// TODO: Add comprehensive input validation
// TODO: Implement proper exception handling
```

---

## Final Assessment

### Team Strengths
1. **Good overall architecture and design**
2. **Excellent integration with other teams**
3. **Strong user experience focus**
4. **Comprehensive account management features**

### Critical Areas Needing Attention
1. **Password security implementation**
2. **Code duplication and consistency**
3. **Security hardening measures**

### Recommendation
**Conditional Approval** - Critical security issues must be fixed before release. The team has built a solid foundation but needs immediate security improvements.

---

## Conclusion

The Accounts Manager team has delivered a functional and user-friendly authentication system with good integration qualities. However, the critical password security vulnerability must be addressed immediately. The team demonstrates good programming skills and understanding of user experience, but needs to strengthen their security implementation.

**Status: Requires immediate security fixes before release approval.**

---

**Review Completed:** July 16, 2025  
**Status:** ⚠️ CONDITIONAL APPROVAL - Security fixes required  
**Priority:** Critical security improvements needed within 24 hours

---

## Appendix

### A. Security Checklist
- ❌ Cryptographic password hashing
- ❌ Password salt implementation  
- ❌ Account lockout mechanisms
- ✅ Basic input validation
- ✅ Data cleanup on deletion
- ⚠️ Session management (basic)

### B. Code Standards Compliance
- ✅ Good naming conventions
- ✅ Adequate documentation
- ✅ Proper author attribution
- ⚠️ Some code duplication
- ⚠️ Inconsistent error handling

### C. User Account Data Structure
```csv
Username,HashedPassword,SecurityQuestion,HashedAnswer
john123,12345678,What is your pet's name?,87654321
```
**Note:** Current hashing is inadequate for production use.
