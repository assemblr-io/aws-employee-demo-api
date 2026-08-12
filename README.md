# Employee API (Kotlin on AWS Lambda)

This module contains a Kotlin implementation of the employee API that can be deployed to AWS API Gateway through AWS SAM.

## 1. Prerequisites
Make sure you have:
- AWS CLI installed and configured
- AWS SAM CLI installed
- an AWS account and a deployment region configured

If you dont have ewither of these CLI casks installed, then use Home brew to install.  
```bash
brew install awscli aws-sam-cli
```
then configure your aws credentials - log into Embark and open IAM.  Create a user, Attach policies directly and check the box next to policy name AdministratorAccess, click next and create user. Now open the user, select Security credentials and then click create access key -> select Command Line Interface (CLI) and then ignore the alternatives, click the checkbox and then next. Ignore the tag values and click create access key.  download your key into your code folder for reference.

Now configure your aws CLI to use this user account.
Example:
```bash
aws configure
```

## 2. Build and package the app
Navigate using the terminal into the project root folder, and then run these commands:
```bash
mvn test package
sam build
```

## 3. Deploy to AWS
Now push the API to AWS - this will build a cloudformation deployment package that you can inspect in AWS.  You will be given the URI for the API at the end of deployment - this is also visible in cloudformation on the deployment bundle as an output value.
```bash
sam deploy --guided
```

The interactive prompts will ask for:
- stack name
- AWS region
- confirmation of changes
- whether to allow SAM to create IAM roles

## 4. After deployment
SAM will output the API endpoint URL. You can test it with postman or:
```bash
curl https://<api-id>.execute-api.<region>.amazonaws.com/prod/employee/all
```

## 5. Redeploy later
After making changes:
```bash
mvn test package
sam build
sam deploy
```
If you make changes and want to republish, simply re-run the same commands above and a change set will be generated.  It is recommended that you include a resource policy for the API that restricts calls to the endpoint by IP address.  Get your mulesoft private space OR your local machine IP address and update the following resource policy in API Manager for the API with your IP addresses in CIDR format:
```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": "*",
      "Action": "execute-api:Invoke",
      "Resource": "arn:aws:execute-api:*:*:*"
    },
    {
      "Effect": "Deny",
      "Principal": "*",
      "Action": "execute-api:Invoke",
      "Resource": "arn:aws:execute-api:*:*:*",
      "Condition": {
        "NotIpAddress": {
          "aws:SourceIp": [
            "1.2.3.4/32",
            "5.6.7.8/32",
            "9.10.11.12/32"
          ]
        }
      }
    }
  ]
}
```

## 6. Test it in Postman or your tool of choice
Now test the endpoint - it will look something like https://vsb59a7o89.execute-api.ap-southeast-2.amazonaws.com/prod 

The URI endpoints in the API Specification are either /all OR /1 or /2 or /3 with these numbers being the emnployee id.
Example:
```bash
https://vsb59a7o89.execute-api.ap-southeast-2.amazonaws.com/prod/employee/all
https://vsb59a7o89.execute-api.ap-southeast-2.amazonaws.com/prod/employee/2
```
