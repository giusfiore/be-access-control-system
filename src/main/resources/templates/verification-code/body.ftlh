<!DOCTYPE html>
<html lang="en">
<head>
    <title>Account Verification</title>
    <meta content="width=device-width, initial-scale=1.0" name="viewport">
    <style>
        :root {
            color-scheme: only light;
        }
    </style>
</head>
<body>
<div style="background-color: #f4f2ef; margin: 0">
    <table style="font-family: 'Proxima Nova', 'Century Gothic', Arial, Verdana, sans-serif; font-size: 14px; color: #5e5e5e; width:98%; max-width: 600px; float: none; margin: 0 auto;"
           border="0" cellpadding="0" cellspacing="0" valign="top" align="left">
        <tr align="middle">
            <td style="padding-top: 30px; padding-bottom: 32px;">
                <img alt="Msc Logo" src="cid:msc-logo"/>
            </td>
        </tr>
        <tr bgcolor="#ffffff">
            <td>
                <table bgcolor="#ffffff"
                       style="width: 100%; line-height: 20px; padding: 32px; border: 1px solid; border-color: #f0f0f0;"
                       cellpadding="0">
                    <tr>
                        <td style="font-size: 22px; line-height: 22px;">
                            Welcome <span>${fullName}</span>,
                        </td>
                    </tr>
                    <tr>
                        <td style="padding-top: 24px">
                            This is the verification code that you can use to proceed with the sign-up:
                        </td>
                    </tr>
                    <tr>
                        <td style="color: #002d62; font-weight: bold; letter-spacing: 1px; padding-top: 24px; text-align: center; font-size: 28px;">
                            ${verificationCode}
                        </td>
                    </tr>
                    <tr>
                        <td style="padding-top: 24px">
                            This is code will expire in ${expireIn} minutes.
                        </td>
                    </tr>
                    <tr>
                        <td style="padding-top: 12px">
                            Best regards,<br>
                            <div style="padding-left: 20px; padding-top: 5px;">
                                Contemporary App team<br>
                            </div>
                        </td>
                    </tr>
                </table>
            </td>
        </tr>
        <tr>
            <td height="48px"></td>
        </tr>
    </table>
</div>
</body>
</html>
