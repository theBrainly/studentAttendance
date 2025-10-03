const mongoose = require('mongoose');
const pkg = require('../package.json');

const healthCheck = async (req, res) => {
    try {
        // Check database connection
        const dbStatus = mongoose.connection.readyState === 1 ? 'connected' : 'disconnected';
        const dbName = mongoose.connection.db ? mongoose.connection.db.databaseName : 'unknown';
        
        // Get server uptime
        const uptime = process.uptime();
        const uptimeFormatted = `${Math.floor(uptime / 3600)}h ${Math.floor((uptime % 3600) / 60)}m ${Math.floor(uptime % 60)}s`;
        
        // Memory usage
        const memUsage = process.memoryUsage();
        const memUsageMB = {
            rss: Math.round(memUsage.rss / 1024 / 1024 * 100) / 100,
            heapTotal: Math.round(memUsage.heapTotal / 1024 / 1024 * 100) / 100,
            heapUsed: Math.round(memUsage.heapUsed / 1024 / 1024 * 100) / 100,
            external: Math.round(memUsage.external / 1024 / 1024 * 100) / 100
        };

        const healthData = {
            status: 'OK',
            timestamp: new Date().toISOString(),
            service: {
                name: pkg.name,
                version: pkg.version,
                description: 'Student Attendance Management System API',
                uptime: uptimeFormatted,
                uptimeSeconds: Math.floor(uptime)
            },
            database: {
                status: dbStatus,
                name: dbName,
                type: 'MongoDB'
            },
            server: {
                environment: process.env.NODE_ENV || 'development',
                port: process.env.PORT || 8000,
                host: '0.0.0.0 (all interfaces)',
                baseUrl: process.env.BASE_URL || 'http://192.168.0.110:8000',
                nodeVersion: process.version,
                platform: process.platform,
                arch: process.arch
            },
            network: {
                localUrl: `http://localhost:${process.env.PORT || 8000}`,
                networkUrl: `http://192.168.0.110:${process.env.PORT || 8000}`,
                accessFrom: 'Any device on the same network'
            },
            memory: {
                usage: memUsageMB,
                unit: 'MB'
            },
            endpoints: {
                health: '/health',
                students: {
                    get: 'GET /get',
                    add: 'POST /add',
                    update: 'PUT /update',
                    delete: 'DELETE /delete'
                },
                reports: {
                    attendance: 'POST /genPdf',
                    percentage: 'POST /percentPdf'
                }
            }
        };

        // Set response headers
        res.setHeader('Content-Type', 'application/json');
        res.setHeader('Cache-Control', 'no-cache');
        
        return res.status(200).json(healthData);
        
    } catch (error) {
        console.error('Health check error:', error);
        
        const errorResponse = {
            status: 'ERROR',
            timestamp: new Date().toISOString(),
            service: {
                name: pkg.name,
                version: pkg.version
            },
            error: {
                message: 'Health check failed',
                details: error.message
            }
        };
        
        return res.status(503).json(errorResponse);
    }
};

// Simple ping endpoint
const ping = (req, res) => {
    res.json({
        message: 'pong',
        timestamp: new Date().toISOString(),
        uptime: process.uptime()
    });
};

module.exports = { healthCheck, ping };