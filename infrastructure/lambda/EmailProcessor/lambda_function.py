import json
import smtplib
import os
import re
from email.message import EmailMessage

def lambda_handler(event, context):
    try:
        # 1. Get the SNS message from the event
        sns_message = event['Records'][0]['Sns']['Message']
        print(f"Received SNS Message: {sns_message}")
        
        # 2. Parse the text format sent by your Java backend
        email_match = re.search(r'Alert for User:\s*(.*?)\n', sns_message)
        title_match = re.search(r'Subject:\s*(.*?)\n', sns_message)
        details_match = re.search(r'Details:\s*([\s\S]*?)Generated automatically', sns_message)
        
        if not (email_match and title_match and details_match):
            print("Could not parse email, subject, or details from the SNS message.")
            return {'statusCode': 400, 'body': 'Invalid message format'}
            
        candidate_email = email_match.group(1).strip()
        subject = title_match.group(1).strip()
        email_body = details_match.group(1).strip()
        
        print(f"Preparing to send email to: {candidate_email}")
        
        # 3. Setup the SMTP Mailer
        # These are fetched from AWS Lambda Environment Variables
        smtp_email = os.environ['SMTP_EMAIL']
        smtp_password = os.environ['SMTP_PASSWORD']
        
        # Build the email
        msg = EmailMessage()
        msg.set_content(email_body)
        msg['Subject'] = subject
        msg['From'] = f"Enterprise Workflow <{smtp_email}>"
        msg['To'] = candidate_email
        
        # 4. Send the email directly to the candidate using Gmail SMTP
        with smtplib.SMTP_SSL('smtp.gmail.com', 465) as smtp:
            smtp.login(smtp_email, smtp_password)
            smtp.send_message(msg)
            
        print(f"Email sent successfully to {candidate_email}")
        return {'statusCode': 200, 'body': 'Email sent successfully!'}
        
    except Exception as e:
        print(f"Error sending email: {str(e)}")
        return {'statusCode': 500, 'body': 'Failed to send email.'}
