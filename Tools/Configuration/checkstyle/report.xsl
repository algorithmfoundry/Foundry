<?xml version="1.0" encoding="UTF-8"?>
<!-- Turns Checkstyle's XML report into a web page: a count for each rule, then
     the violations in each file. -->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8"/>
    <!-- File names are shown relative to this folder. -->
    <xsl:param name="basedir"/>
    <xsl:key name="rule" match="error" use="@source"/>

    <xsl:template match="/checkstyle">
        <html>
            <head>
                <title>Checkstyle report</title>
                <style>
                    body { font-family: sans-serif; }
                    td, th { padding: 2px 12px 2px 0; text-align: left; vertical-align: top; }
                </style>
            </head>
            <body>
                <h1>Checkstyle report</h1>
                <p>
                    <xsl:value-of select="count(file/error)"/> violations in
                    <xsl:value-of select="count(file[error])"/> of
                    <xsl:value-of select="count(file)"/> files.
                </p>
                <table>
                    <tr><th>Rule</th><th>Violations</th></tr>
                    <xsl:for-each select="file/error[generate-id() = generate-id(key('rule', @source)[1])]">
                        <xsl:sort select="count(key('rule', @source))" data-type="number" order="descending"/>
                        <tr>
                            <td><xsl:call-template name="rule-name"/></td>
                            <td><xsl:value-of select="count(key('rule', @source))"/></td>
                        </tr>
                    </xsl:for-each>
                </table>
                <xsl:for-each select="file[error]">
                    <xsl:sort select="@name"/>
                    <h2><xsl:value-of select="substring(@name, string-length($basedir) + 2)"/></h2>
                    <table>
                        <tr><th>Line</th><th>Rule</th><th>Message</th></tr>
                        <xsl:for-each select="error">
                            <tr>
                                <td><xsl:value-of select="@line"/></td>
                                <td><xsl:call-template name="rule-name"/></td>
                                <td><xsl:value-of select="@message"/></td>
                            </tr>
                        </xsl:for-each>
                    </table>
                </xsl:for-each>
            </body>
        </html>
    </xsl:template>

    <xsl:template name="rule-name">
        <xsl:value-of select="substring-after(@source, 'com.puppycrawl.tools.checkstyle.checks.')"/>
    </xsl:template>
</xsl:stylesheet>
