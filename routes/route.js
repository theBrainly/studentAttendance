const express=require('express');
const {getStudent,addStudent,updateStudent,deleteStudent} = require('../controllers/improvedController');
const {genPdf,percentPdfGen} = require('../controllers/modernPdfController');
const {healthCheck, ping} = require('../controllers/healthController');
const route = express.Router();

// Root endpoint - API information
route.get('/', (req, res) => {
    res.json({
        message: 'Student Attendance Management System API',
        version: '1.0.0',
        status: 'Running',
        access: {
            local: `http://localhost:${process.env.PORT || 8000}`,
            network: `http://192.168.0.110:${process.env.PORT || 8000}`,
            note: 'Use network URL to access from other devices on the same WiFi'
        },
        endpoints: {
            health: 'GET /health - Health check with detailed system info',
            ping: 'GET /ping - Simple ping endpoint',
            students: {
                get: 'GET /get - Get all students',
                add: 'POST /add - Add new students',
                update: 'PUT /update - Update student attendance',
                delete: 'DELETE /delete - Delete students'
            },
            reports: {
                attendance: 'POST /genPdf - Generate attendance PDF',
                percentage: 'POST /percentPdf - Generate percentage PDF'
            }
        },
        documentation: 'See /health for system status'
    });
});

// Health endpoints
route.get('/health', healthCheck);
route.get('/ping', ping);

// Student management endpoints
route.get('/get',getStudent);
route.post('/add',addStudent);
route.put('/update',updateStudent);
route.delete('/delete',deleteStudent);

// PDF generation endpoints
route.post('/genPdf',genPdf);
route.post('/percentPdf',percentPdfGen);

module.exports = route;