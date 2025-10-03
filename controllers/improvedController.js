const studentModel = require('../models/model');

const getStudent = async (req, res) => {
    try {
        const students = await studentModel.find();
        return res.status(200).json({ students });
    } catch (error) {
        console.error('Error fetching students:', error);
        return res.status(500).json({ message: "Something went wrong!" });
    }
};

const addStudent = async (req, res) => {
    try {
        const students = req.body;
        
        if (!Array.isArray(students) || students.length === 0) {
            return res.status(400).json({ message: "Invalid data provided" });
        }

        const results = [];
        const errors = [];

        // Process each student and collect results
        for (const student of students) {
            try {
                const { name, rollno } = student;
                
                if (!name || !rollno) {
                    errors.push({ rollno, message: "Name and roll number are required" });
                    continue;
                }

                // Check if student already exists
                const existingStudent = await studentModel.findOne({ rollno });
                if (existingStudent) {
                    errors.push({ rollno, message: "Student already exists" });
                    continue;
                }

                const newStudent = new studentModel({
                    name,
                    rollno,
                    attended_classes: 0,
                    total_classes: 0,
                    percent: 0
                });

                await newStudent.save();
                results.push({ rollno, name, message: "Added successfully" });
            } catch (error) {
                console.error(`Error adding student ${student.rollno}:`, error);
                errors.push({ rollno: student.rollno, message: "Failed to add student" });
            }
        }

        if (errors.length > 0 && results.length === 0) {
            return res.status(400).json({ message: "Failed to add any students" });
        }

        return res.status(201).json({ 
            message: `Successfully added ${results.length} student(s)${errors.length > 0 ? `, ${errors.length} failed` : ''}`
        });
    } catch (error) {
        console.error('Error in addStudent:', error);
        return res.status(500).json({ message: "Something went wrong!" });
    }
};

const updateStudent = async (req, res) => {
    try {
        const students = req.body;
        
        if (!Array.isArray(students) || students.length === 0) {
            return res.status(400).json({ message: "Invalid data provided" });
        }

        const results = [];
        const errors = [];

        // Process each student update
        for (const student of students) {
            try {
                const { _id, name, rollno, attended_class } = student;
                
                if (!_id) {
                    errors.push({ rollno, message: "Student ID is required" });
                    continue;
                }

                const existingStudent = await studentModel.findById(_id);
                if (!existingStudent) {
                    errors.push({ rollno, message: "Student not found" });
                    continue;
                }

                const attended_classes = parseInt(existingStudent.attended_classes) + parseInt(attended_class || 0);
                const total_classes = parseInt(existingStudent.total_classes) + 1;
                const percent = total_classes > 0 ? ((attended_classes / total_classes) * 100).toFixed(2) : 0;

                const updatedStudent = await studentModel.findByIdAndUpdate(
                    _id,
                    {
                        name: name || existingStudent.name,
                        rollno: rollno || existingStudent.rollno,
                        attended_classes,
                        total_classes,
                        percent: parseFloat(percent)
                    },
                    { new: true }
                );

                results.push({ 
                    rollno: updatedStudent.rollno, 
                    name: updatedStudent.name, 
                    message: "Updated successfully",
                    attendance: `${attended_classes}/${total_classes} (${percent}%)`
                });
            } catch (error) {
                console.error(`Error updating student ${student._id}:`, error);
                errors.push({ rollno: student.rollno, message: "Failed to update student" });
            }
        }

        if (errors.length > 0 && results.length === 0) {
            return res.status(400).json({ message: "Failed to update any students" });
        }

        return res.status(200).json({ 
            message: `Successfully updated ${results.length} student(s)${errors.length > 0 ? `, ${errors.length} failed` : ''}`
        });
    } catch (error) {
        console.error('Error in updateStudent:', error);
        return res.status(500).json({ message: "Something went wrong!" });
    }
};

const deleteStudent = async (req, res) => {
    try {
        const students = req.body;
        
        if (!Array.isArray(students) || students.length === 0) {
            return res.status(400).json({ message: "Invalid data provided" });
        }

        const results = [];
        const errors = [];

        // Process each student deletion
        for (const student of students) {
            try {
                const { _id } = student;
                
                if (!_id) {
                    errors.push({ id: _id, message: "Student ID is required" });
                    continue;
                }

                const deletedStudent = await studentModel.findByIdAndDelete(_id);
                if (!deletedStudent) {
                    errors.push({ id: _id, message: "Student not found" });
                    continue;
                }

                results.push({ 
                    id: _id, 
                    rollno: deletedStudent.rollno,
                    name: deletedStudent.name,
                    message: "Deleted successfully" 
                });
            } catch (error) {
                console.error(`Error deleting student ${student._id}:`, error);
                errors.push({ id: student._id, message: "Failed to delete student" });
            }
        }

        if (errors.length > 0 && results.length === 0) {
            return res.status(400).json({ message: "Failed to delete any students" });
        }

        return res.status(200).json({ 
            message: `Successfully deleted ${results.length} student(s)${errors.length > 0 ? `, ${errors.length} failed` : ''}`
        });
    } catch (error) {
        console.error('Error in deleteStudent:', error);
        return res.status(500).json({ message: "Something went wrong!" });
    }
};

module.exports = { getStudent, addStudent, updateStudent, deleteStudent };