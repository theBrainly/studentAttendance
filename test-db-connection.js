require('dotenv').config();
const mongoose = require('mongoose');

console.log('🔍 Testing MongoDB Atlas connection...\n');

// Test connection
const testConnection = async () => {
    try {
        console.log('📡 Connecting to MongoDB Atlas...');
        console.log('Connection URI:', process.env.MONGODB_URI ? 'URI found in .env' : 'URI not found in .env');
        
        if (!process.env.MONGODB_URI) {
            throw new Error('MONGODB_URI not found in .env file');
        }

        // Connect to MongoDB Atlas
        await mongoose.connect(process.env.MONGODB_URI);
        
        console.log('✅ Database connected successfully!');
        console.log('📊 Connection details:');
        console.log('   - Database:', mongoose.connection.db.databaseName);
        console.log('   - Host:', mongoose.connection.host);
        console.log('   - Port:', mongoose.connection.port || 'N/A (Atlas)');
        console.log('   - ReadyState:', mongoose.connection.readyState);
        
        // Test a simple operation
        console.log('\n🧪 Testing database operations...');
        const collections = await mongoose.connection.db.listCollections().toArray();
        console.log('📋 Available collections:', collections.length > 0 ? collections.map(c => c.name) : 'None (empty database)');
        
        console.log('\n🎉 All tests passed! Your MongoDB Atlas connection is working perfectly.');
        
    } catch (error) {
        console.error('❌ Database connection failed:');
        console.error('Error:', error.message);
        
        if (error.message.includes('authentication failed')) {
            console.error('\n💡 Possible solutions:');
            console.error('   - Check username and password in connection string');
            console.error('   - Ensure database user has proper permissions');
        } else if (error.message.includes('ENOTFOUND')) {
            console.error('\n💡 Possible solutions:');
            console.error('   - Check cluster URL in connection string');
            console.error('   - Verify internet connection');
        } else if (error.message.includes('IP not whitelisted')) {
            console.error('\n💡 Possible solutions:');
            console.error('   - Add your IP address to Atlas Network Access');
            console.error('   - Use 0.0.0.0/0 for development (allow all IPs)');
        }
    } finally {
        // Close connection
        await mongoose.connection.close();
        console.log('\n🔌 Connection closed.');
        process.exit(0);
    }
};

// Run the test
testConnection();