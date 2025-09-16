import java.time.LocalDate;
import java.util.*;


final class MedicalRecord {
    private final String recordId, patientDNA, bloodType;
    private final String[] allergies, medicalHistory;
    private final LocalDate birthDate;

    public MedicalRecord(String recordId, String patientDNA, String[] allergies,
                         String[] medicalHistory, LocalDate birthDate, String bloodType) {
        if (recordId == null || recordId.isBlank() || patientDNA == null || bloodType == null)
            throw new IllegalArgumentException("Invalid medical record data");
        this.recordId = recordId;
        this.patientDNA = patientDNA;
        this.allergies = Arrays.copyOf(allergies, allergies.length);
        this.medicalHistory = Arrays.copyOf(medicalHistory, medicalHistory.length);
        this.birthDate = birthDate;
        this.bloodType = bloodType;
    }

    public String getRecordId() { return recordId; }
    public String getPatientDNA() { return patientDNA; }
    public String[] getAllergies() { return Arrays.copyOf(allergies, allergies.length); }
    public String[] getMedicalHistory() { return Arrays.copyOf(medicalHistory, medicalHistory.length); }
    public LocalDate getBirthDate() { return birthDate; }
    public String getBloodType() { return bloodType; }
    public final boolean isAllergicTo(String substance) {
        return Arrays.asList(allergies).contains(substance);
    }

    @Override
    public String toString() {
        return "MedicalRecord{" + "recordId='" + recordId + "', bloodType='" + bloodType + "'}";
    }
}


class Patient {
    private final String patientId;
    private final MedicalRecord medicalRecord;
    private String currentName, emergencyContact, insuranceInfo;
    private int roomNumber;
    private String attendingPhysician;

    Patient(String name) {
        this(UUID.randomUUID().toString(),
             new MedicalRecord("TEMP-" + UUID.randomUUID(), "TEMP-DNA",
                     new String[]{}, new String[]{}, LocalDate.now(), "Unknown"));
        this.currentName = name;
    }

    Patient(String id, MedicalRecord record) {
        this.patientId = id;
        this.medicalRecord = record;
    }

    Patient(String id, MedicalRecord record, String name, String emergencyContact,
            String insuranceInfo, int roomNumber, String physician) {
        this(id, record);
        this.currentName = name;
        this.emergencyContact = emergencyContact;
        this.insuranceInfo = insuranceInfo;
        this.roomNumber = roomNumber;
        this.attendingPhysician = physician;
    }

    String getBasicInfo() { return currentName + " in room " + roomNumber; }
    public String getPublicInfo() { return "Patient: " + currentName + " (Room " + roomNumber + ")"; }

    public String getCurrentName() { return currentName; }
    public void setCurrentName(String currentName) { this.currentName = currentName; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getInsuranceInfo() { return insuranceInfo; }
    public void setInsuranceInfo(String insuranceInfo) { this.insuranceInfo = insuranceInfo; }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }

    public String getAttendingPhysician() { return attendingPhysician; }
    public void setAttendingPhysician(String attendingPhysician) { this.attendingPhysician = attendingPhysician; }

    public MedicalRecord getMedicalRecord() { return medicalRecord; }

    @Override
    public String toString() {
        return "Audit[Patient=" + patientId + ", Name=" + currentName +
                ", Room=" + roomNumber + ", Physician=" + attendingPhysician + "]";
    }
}


class Doctor {
    private final String licenseNumber, specialty;
    private final Set<String> certifications;
    public Doctor(String licenseNumber, String specialty, Set<String> certifications) {
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
        this.certifications = Collections.unmodifiableSet(new HashSet<>(certifications));
    }
    public String getLicenseNumber() { return licenseNumber; }
    public String getSpecialty() { return specialty; }
    public Set<String> getCertifications() { return certifications; }
}

class Nurse {
    private final String nurseId, shift;
    private final List<String> qualifications;
    public Nurse(String nurseId, String shift, List<String> qualifications) {
        this.nurseId = nurseId;
        this.shift = shift;
        this.qualifications = Collections.unmodifiableList(new ArrayList<>(qualifications));
    }
    public String getNurseId() { return nurseId; }
    public String getShift() { return shift; }
    public List<String> getQualifications() { return qualifications; }
}

class Administrator {
    private final String adminId;
    private final List<String> accessPermissions;
    public Administrator(String adminId, List<String> accessPermissions) {
        this.adminId = adminId;
        this.accessPermissions = Collections.unmodifiableList(new ArrayList<>(accessPermissions));
    }
    public String getAdminId() { return adminId; }
    public List<String> getAccessPermissions() { return accessPermissions; }
}


class HospitalSystem {
    private final Map<String, Object> patientRegistry = new HashMap<>();
    public static final int MAX_PATIENTS = 1000;
    public static final String POLICY_PRIVACY = "STRICT";

    public boolean admitPatient(Object patient, Object staff) {
        if (validateStaffAccess(staff, patient)) {
            patientRegistry.put(UUID.randomUUID().toString(), patient);
            return true;
        }
        return false;
    }

    private boolean validateStaffAccess(Object staff, Object patient) {
        if (!(patient instanceof Patient)) return false;
        if (staff instanceof Doctor || staff instanceof Nurse || staff instanceof Administrator) return true;
        return false;
    }

    List<Object> getPatients() { return new ArrayList<>(patientRegistry.values()); }

    @Override
    public String toString() {
        return "HospitalSystem Registry Size: " + patientRegistry.size();
    }
}


class MainDemo {
    public static void main(String[] args) {
        MedicalRecord record = new MedicalRecord("REC-001","DNA-XYZ",
                new String[]{"Peanuts"}, new String[]{"Asthma"}, LocalDate.of(1990,5,20),"O+");
        Patient p1 = new Patient("P001", record,"Alice","123-456","BlueShield",101,"Dr. Smith");
        Doctor doc = new Doctor("LIC-123","Cardiology",Set.of("ACLS","BLS"));

        HospitalSystem system = new HospitalSystem();
        boolean admitted = system.admitPatient(p1, doc);
        System.out.println("Admitted: " + admitted);
        System.out.println(p1.getPublicInfo());
        System.out.println(system);
    }
}
