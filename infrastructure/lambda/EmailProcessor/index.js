const nodemailer = require('nodemailer');

exports.handler = async (event) => {
    try {
        // 1. Get the SNS message from the event
        const snsMessage = event.Records[0].Sns.Message;
        console.log("Received SNS Message:", snsMessage);

        // 2. Parse the text format sent by your Java backend
        // Format is:
        // Alert for User: [email]
        // Subject: [title]
        // Details: [message]
        // 
        // Generated automatically by Workflow AI.
        
        const emailMatch = snsMessage.match(/Alert for User: (.*?)\n/);
        const titleMatch = snsMessage.match(/Subject: (.*?)\n/);
        const detailsMatch = snsMessage.match(/Details: ([\s\S]*?)Generated automatically/);

        if (!emailMatch || !titleMatch || !detailsMatch) {
            console.error("Could not parse email, subject, or details from the SNS message.");
            return { statusCode: 400, body: 'Invalid message format' };
        }

        const candidateEmail = emailMatch[1].trim();
        const subject = titleMatch[1].trim();
        const emailBody = detailsMatch[1].trim();

        console.log(`Preparing to send email to: ${candidateEmail}`);

        // 3. Set up the SMTP Mailer (Nodemailer)
        // You will provide these as Environment Variables in your AWS Lambda configuration
        const transporter = nodemailer.createTransport({
            service: 'gmail', // You can change this if you use Outlook, etc.
            auth: {
                user: process.env.SMTP_EMAIL,     // e.g. your-email@gmail.com
                pass: process.env.SMTP_PASSWORD   // e.g. your Gmail App Password
            }
        });

        // 4. Send the email directly to the candidate
        const info = await transporter.sendMail({
            from: `"Enterprise Workflow" <${process.env.SMTP_EMAIL}>`,
            to: candidateEmail,
            subject: subject,
            text: emailBody
        });

        console.log("Email sent successfully: " + info.messageId);
        
        return { statusCode: 200, body: 'Email sent successfully!' };

    } catch (error) {
        console.error("Error sending email:", error);
        return { statusCode: 500, body: 'Failed to send email.' };
    }
};
