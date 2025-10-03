require('dotenv').config();
const express=require('express');
const route = require('./routes/route');
const cors = require('cors');
const app=express();
const path=require('path');

const mongoose=require('mongoose');

// MongoDB connection with modern syntax
mongoose.connect(process.env.MONGODB_URI || 'mongodb://localhost:27017/studentDB')
.then(() => {
    console.log("Database connected successfully");
})
.catch((err) => {
    console.error("Database connection error:", err);
    process.exit(1);
});

app.use(cors());
app.use(express.json());
app.use('/attendence',express.static(path.join(__dirname,'attendence')));

app.use('/',route);


const PORT = process.env.PORT || 8000;
const HOST = '0.0.0.0'; // Bind to all network interfaces

app.listen(PORT, HOST, () => {
    console.log(`Server started at http://0.0.0.0:${PORT}`);
    console.log(`Access your API at:`);
    console.log(`  Local:    http://localhost:${PORT}`);
    console.log(`  Network:  http://192.168.0.110:${PORT}`);
    console.log(`  Health:   http://192.168.0.110:${PORT}/health`);
});