# GitHub Repository Bug Report - Personal Finance Manager

**Report Date:** July 20, 2025  
**Report Time:** 15:30:00  
**Project:** Personal Finance Manager (PFM)  
**QA Tester:** Karl (Testing Team Lead)  
**Source:** **ACTUAL GITHUB REPOSITORY CODE** - Integration Branch  
**Build Status:** ❌ **CRITICAL FAILURE** - 23 Compilation Errors

⚠️ **IMPORTANT: THIS IS THE ACTUAL GITHUB CODE STATE - TEAMS MUST FIX THESE ISSUES**

---

## 🚨 EXECUTIVE SUMMARY

**CURRENT GITHUB STATE:** The repository contains **23 compilation errors** that completely prevent building the application. **NO FIXES HAVE BEEN IMPLEMENTED** - this is what teams will encounter when they pull from GitHub.

**PROFESSOR REQUIREMENTS NOT IMPLEMENTED:**
- ❌ **"dollars only, no cents needed so no bigdecimal"** - Code still uses BigDecimal everywhere
- ❌ **"we don't need hash using salt[] for login info"** - Status unknown due to build failure

---

## 🎯 WHAT EACH TEAM NEEDS TO FIX

### **🏢 STORAGE MANAGER TEAM** - **18 CRITICAL ERRORS TO FIX**
**Team Members:** Yasmin, Wendy, Nathan, David  
**Status:** ❌ **COMPLETELY BROKEN** - Blocking all other teams

#### **Error 1: Missing BigDecimal Import (Multiple Files)**
**Files:** Transaction.java, TransactionDocumentation.java
```java
// CURRENT GITHUB CODE (BROKEN):
private final BigDecimal amount;  // ERROR: BigDecimal not imported

// TEAM NEEDS TO ADD:
import java.math.BigDecimal;
```

#### **Error 2: Missing Collections Import**
**File:** TransactionDocumentation.java:142
```java
// CURRENT GITHUB CODE (BROKEN):
Collections.sort(transactions);  // ERROR: Collections not imported

// TEAM NEEDS TO ADD:
import java.util.Collections;
```

#### **Error 3: Public Class Main in Wrong File**
**File:** TransactionDocumentation.java:369
```java
// CURRENT GITHUB CODE (BROKEN):
public class Main {  // ERROR: public class in wrong file

// TEAM NEEDS TO CHANGE TO:
class Main {  // Make it package-private
```

#### **Error 4: Missing get() Method**
**Impact:** ReportGenerator.java:317 and PredictionEngine.java:28 expect this method
```java
// CURRENT GITHUB CODE (BROKEN):
// No get(int year) method exists in TransactionDocumentation

// TEAM NEEDS TO IMPLEMENT:
public List<Transaction> get(int year) {
    // Implementation required
}
```

### **📊 REPORTS & PREDICTION TEAM** - **3 CRITICAL ERRORS TO FIX**

#### **Error 1: ReportResult Doesn't Implement CSVFormatable**
**File:** ReportResult.java
```java
// CURRENT GITHUB CODE (BROKEN):
public class ReportResult {  // No CSVFormatable implementation

// TEAM NEEDS TO CHANGE TO:
public class ReportResult implements CSVFormatable {
    @Override
    public String toCSVFormat() {
        // Implementation required
    }
}
```

#### **Error 2: BigDecimal Usage in Test Data**
**File:** TransactionDocumentation.java:387-390
```java
// CURRENT GITHUB CODE (BROKEN):
mockResult.add(new ReportResult("January", new BigDecimal("1000.00"), new BigDecimal("500.00")));

// NOTE: Professor said "dollars only, no cents needed so no bigdecimal"
// TEAM NEEDS TO DECIDE: Convert to int or fix imports
```

### **🔗 INTEGRATION TEAM** - **1 CRITICAL ERROR TO FIX**

#### **Error 1: Wrong Method Signature**
**File:** PersonalFinanceManager.java:60
```java
// CURRENT GITHUB CODE (BROKEN):
TransactionDocumentation.start(user.getUsername(), input);  // ERROR: Too many parameters

// TEAM NEEDS TO CHANGE TO:
TransactionDocumentation.start(user.getUsername());  // Method only accepts 1 parameter
```

---

## 📊 CURRENT GITHUB CODE ANALYSIS

### **Transaction.java** (Storage Manager Team)
```java
// ACTUAL GITHUB CODE:
final class Transaction implements CSVFormatable, Comparable<Transaction> {
    private final BigDecimal amount;  // ❌ BigDecimal not imported
    
    public Transaction(String date, String category, BigDecimal amount, Type type) {  // ❌ BigDecimal not imported
        // ...
    }
    
    public BigDecimal getAmount() {  // ❌ BigDecimal not imported
        return amount;
    }
}
```

### **ReportResult.java** (Reports & Prediction Team)
```java
// ACTUAL GITHUB CODE:
import java.math.BigDecimal;  // ✅ Import exists

public class ReportResult {  // ❌ Does NOT implement CSVFormatable
    private final BigDecimal totalIncome;
    private final BigDecimal totalExpense;
    private final BigDecimal net;
    
    // ❌ No toCSVFormat() method
}
```

### **TransactionDocumentation.java** (Storage Manager Team)
```java
// ACTUAL GITHUB CODE:
// ❌ Missing: import java.math.BigDecimal;
// ❌ Missing: import java.util.Collections;

class TransactionDocumentation {
    // ❌ Missing: public List<Transaction> get(int year) method
    
    // Line 142:
    Collections.sort(transactions);  // ❌ Collections not imported
    
    // Line 369:
    public class Main {  // ❌ public class in wrong file
}
```

---

## 🚨 PROFESSOR REQUIREMENTS STATUS

### **Requirement 1: "dollars only, no cents needed so no bigdecimal"**
**Current GitHub Status:** ❌ **NOT IMPLEMENTED**
- Transaction.java uses BigDecimal for amounts
- ReportResult.java uses BigDecimal for all monetary values
- TransactionDocumentation.java uses BigDecimal calculations
- **Teams need to decide:** Convert entire system to int

### **Requirement 2: "we don't need hash using salt[] for login info"**
**Current GitHub Status:** ⚠️ **UNKNOWN** (cannot test due to compilation failure)
- AccountManager.java status unknown
- **Accounts Manager Team needs to verify and implement**

---

## 🔧 WHAT TEAMS MUST DO NOW

### **IMMEDIATE PRIORITY (Next 30 minutes) - Storage Manager Team:**
1. Add missing imports to fix compilation
2. Implement missing get() method
3. Fix public class Main issue

### **HIGH PRIORITY (Next 2 hours) - All Teams:**
1. **Storage Manager:** Complete all 18 fixes
2. **Reports & Prediction:** Make ReportResult implement CSVFormatable
3. **Integration:** Fix method signature mismatch
4. **All Teams:** Coordinate on BigDecimal vs int decision

### **PROFESSOR REQUIREMENTS (Next 4 hours) - All Teams:**
1. **Decision:** Keep BigDecimal (add imports) OR convert to int per professor
2. **Accounts Manager:** Implement simplified login (no salt[])
3. **Testing:** Verify all professor requirements met

---

## 📈 BUILD STATUS TRACKING

### **Current GitHub State:**
```bash
Building Personal Finance Manager - Beta Release...
Compiling source files...
23 errors
Compilation failed!
```

### **What Teams Need to Achieve:**
```bash
Building Personal Finance Manager - Beta Release...
Compiling source files...
Compilation successful!
Creating Beta.jar...
Build completed successfully!
```

---

## 🧪 TESTING BLOCKERS

**Cannot Test Until Teams Fix:**
- ❌ **Unit Tests:** 23 compilation errors prevent any testing
- ❌ **Integration Tests:** Methods don't exist or have wrong signatures
- ❌ **Functional Tests:** No working build to test
- ❌ **Professor Requirements:** Cannot verify due to build failure

**Testing Ready After Fixes:**
- ✅ **Transaction Creation:** Test with correct data types
- ✅ **File I/O:** Test CSV reading/writing
- ✅ **Integration:** Test team component interactions
- ✅ **Professor Specs:** Validate "dollars only" and simplified login

---

## 🚨 CRITICAL PATH FOR TEAMS

### **Dependency Chain:**
1. **Storage Manager fixes imports** → Other teams can start working
2. **Storage Manager implements get() method** → Reports & Prediction unblocked
3. **Reports team fixes CSVFormatable** → Upload functionality works
4. **Integration team fixes method calls** → Full workflow functional
5. **All teams coordinate on BigDecimal vs int** → Professor requirements met

### **Timeline Estimates:**
- **Phase 1 (30 min):** Storage Manager import fixes
- **Phase 2 (1 hour):** Storage Manager get() method implementation
- **Phase 3 (30 min):** Reports CSVFormatable implementation
- **Phase 4 (15 min):** Integration method signature fix
- **Phase 5 (3 hours):** All teams BigDecimal → int conversion (if chosen)

**TOTAL ESTIMATED TIME:** 5 hours for fully working system

---

## 🎯 SUCCESS CRITERIA

### **Milestone 1: Compilation Success**
- [ ] 0 compilation errors
- [ ] JAR file creates successfully
- [ ] All imports resolved

### **Milestone 2: Basic Functionality**
- [ ] Transaction creation works
- [ ] File reading/writing functional
- [ ] Team integration points connected

### **Milestone 3: Professor Requirements**
- [ ] Data type decision implemented (BigDecimal vs int)
- [ ] Simplified login implemented
- [ ] All specifications verified

---

## 🏁 CONCLUSION

**THIS IS THE ACTUAL GITHUB REPOSITORY STATE** that teams will encounter. **No fixes have been implemented** - teams must resolve these 23 compilation errors to make the system functional.

**Key Points:**
- ❌ **23 compilation errors** block all development
- ❌ **Professor requirements** not yet implemented
- ❌ **No team can test** until Storage Manager fixes imports
- ✅ **Clear path to success** with team coordination

**Teams must work together to transform this broken codebase into a working system that meets Professor requirements.**

---

**Report Generated:** July 20, 2025 - 15:30:00  
**QA Tester:** Karl (Testing Team Lead)  
**Repository State:** **ORIGINAL GITHUB CODE (UNMODIFIED)**  
**Status:** 🚨 **TEAMS MUST FIX ALL ISSUES**  
**Distribution:** All Team Leads, Project Manager, Professor Mitch
