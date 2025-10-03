const puppeteer = require('puppeteer');
const handlebars = require('handlebars');
const fs = require('fs').promises;
const path = require('path');

// Register Handlebars helper for conditional comparison
handlebars.registerHelper('ifCond', function (v1, operator, v2, options) {
    switch (operator) {
        case '===':
            return (v1 === v2) ? options.fn(this) : options.inverse(this);
        case '!==':
            return (v1 !== v2) ? options.fn(this) : options.inverse(this);
        case '<':
            return (v1 < v2) ? options.fn(this) : options.inverse(this);
        case '<=':
            return (v1 <= v2) ? options.fn(this) : options.inverse(this);
        case '>':
            return (v1 > v2) ? options.fn(this) : options.inverse(this);
        case '>=':
            return (v1 >= v2) ? options.fn(this) : options.inverse(this);
        default:
            return options.inverse(this);
    }
});

const generatePDF = async (templatePath, data, outputPath) => {
    try {
        // Read HTML template
        const templateHtml = await fs.readFile(templatePath, 'utf8');
        
        // Compile template with Handlebars
        const template = handlebars.compile(templateHtml);
        const html = template(data);

        // Launch Puppeteer browser
        const browser = await puppeteer.launch({
            headless: 'new',
            args: ['--no-sandbox', '--disable-setuid-sandbox']
        });
        
        const page = await browser.newPage();
        
        // Set content and generate PDF
        await page.setContent(html, { waitUntil: 'networkidle0' });
        
        await page.pdf({
            path: outputPath,
            format: 'A3',
            printBackground: true,
            margin: {
                top: '10mm',
                bottom: '10mm',
                left: '10mm',
                right: '10mm'
            },
            displayHeaderFooter: true,
            headerTemplate: '<div style="text-align: center; width: 100%; font-size: 14px; padding: 10px;"><h1>IERT, Prayagraj</h1><h2>CSE(A2)</h2></div>',
            footerTemplate: '<div style="text-align: center; width: 100%; font-size: 10px; padding: 5px;">Page <span class="pageNumber"></span> of <span class="totalPages"></span></div>'
        });

        await browser.close();
        
        return true;
    } catch (error) {
        console.error('PDF generation error:', error);
        throw error;
    }
};

const genPdf = async (req, res) => {
    try {
        const users = req.body;
        
        if (!Array.isArray(users) || users.length === 0) {
            return res.status(400).json({ message: "Invalid data provided" });
        }

        const templatePath = path.join(__dirname, '../pdfTemplate/template.html');
        const outputPath = path.join(__dirname, '../attendence/output.pdf');
        
        await generatePDF(templatePath, { users }, outputPath);
        
        const baseUrl = process.env.BASE_URL || `http://localhost:${process.env.PORT || 8000}`;
        const pdfUrl = `${baseUrl}/attendence/output.pdf`;
        
        return res.status(201).json({ message: pdfUrl });
    } catch (error) {
        console.error('PDF generation failed:', error);
        return res.status(500).json({ message: "PDF generation failed" });
    }
};

const percentPdfGen = async (req, res) => {
    try {
        const users = req.body;
        
        if (!Array.isArray(users) || users.length === 0) {
            return res.status(400).json({ message: "Invalid data provided" });
        }

        const templatePath = path.join(__dirname, '../pdfTemplate/percentTemplate.html');
        const outputPath = path.join(__dirname, '../attendence/percentOutput.pdf');
        
        await generatePDF(templatePath, { users }, outputPath);
        
        const baseUrl = process.env.BASE_URL || `http://localhost:${process.env.PORT || 8000}`;
        const pdfUrl = `${baseUrl}/attendence/percentOutput.pdf`;
        
        return res.status(201).json({ message: pdfUrl });
    } catch (error) {
        console.error('PDF generation failed:', error);
        return res.status(500).json({ message: "PDF generation failed" });
    }
};

module.exports = { genPdf, percentPdfGen };