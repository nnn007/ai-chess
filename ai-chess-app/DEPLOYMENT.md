# Deployment Guide

This guide provides instructions for deploying the AI Chess Application in various environments.

## Quick Start

### Local Development
```bash
# 1. Set environment variables
export OPENAI_API_KEY="your-api-key-here"

# 2. Build and run
mvn clean package
java -jar target/ai-chess-app-1.0.0.jar
```

### Production Deployment

#### Option 1: JAR Deployment
```bash
# 1. Build the application
mvn clean package -Dmaven.test.skip=true

# 2. Copy JAR to server
scp target/ai-chess-app-1.0.0.jar user@server:/opt/chess-app/

# 3. Create systemd service (optional)
sudo nano /etc/systemd/system/chess-app.service
```

Example systemd service file:
```ini
[Unit]
Description=AI Chess Application
After=network.target

[Service]
Type=simple
User=chess
WorkingDirectory=/opt/chess-app
ExecStart=/usr/bin/java -jar ai-chess-app-1.0.0.jar
Environment=OPENAI_API_KEY=your-api-key-here
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

#### Option 2: Docker Deployment
Create a `Dockerfile`:
```dockerfile
FROM openjdk:11-jre-slim

WORKDIR /app
COPY target/ai-chess-app-1.0.0.jar app.jar

EXPOSE 8080

ENV OPENAI_API_KEY=""

CMD ["java", "-jar", "app.jar"]
```

Build and run:
```bash
docker build -t ai-chess-app .
docker run -p 8080:8080 -e OPENAI_API_KEY="your-key" ai-chess-app
```

## Environment Configuration

### Required Environment Variables
- `OPENAI_API_KEY`: Your OpenAI API key

### Optional Configuration
- `SERVER_PORT`: Server port (default: 8080)
- `SPRING_PROFILES_ACTIVE`: Active Spring profiles

### Production Settings
For production, consider these application.properties modifications:

```properties
# Production database (replace H2)
spring.datasource.url=jdbc:postgresql://localhost:5432/chess_db
spring.datasource.username=chess_user
spring.datasource.password=secure_password
spring.jpa.hibernate.ddl-auto=validate

# Security
server.error.include-stacktrace=never
server.error.include-message=never

# Logging
logging.level.com.aichess=INFO
logging.file.name=/var/log/chess-app/application.log
```

## Database Setup

### Development (H2)
No setup required - uses in-memory database.

### Production (PostgreSQL)
```sql
-- Create database and user
CREATE DATABASE chess_db;
CREATE USER chess_user WITH PASSWORD 'secure_password';
GRANT ALL PRIVILEGES ON DATABASE chess_db TO chess_user;

-- Run application to create tables automatically
```

## Security Considerations

1. **API Key Security**
   - Never commit API keys to version control
   - Use environment variables or secure key management
   - Rotate keys regularly

2. **Database Security**
   - Use strong passwords
   - Enable SSL connections
   - Regular backups

3. **Network Security**
   - Use HTTPS in production
   - Configure firewall rules
   - Consider reverse proxy (nginx/Apache)

## Monitoring

### Health Checks
- Endpoint: `GET /api/chess/health`
- Expected response: `{"status":"UP","service":"AI Chess Application"}`

### Logging
- Application logs include request/response details
- Monitor for OpenAI API errors
- Track game creation and completion rates

### Metrics (Future Enhancement)
Consider adding Spring Boot Actuator for production metrics:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

## Scaling Considerations

### Horizontal Scaling
- Application is stateless (except for database)
- Can run multiple instances behind load balancer
- Session data stored in database

### Database Scaling
- Consider read replicas for game history
- Implement connection pooling
- Monitor query performance

### Caching
- Add Redis for session management
- Cache frequently accessed games
- Implement move validation caching

## Backup and Recovery

### Database Backup
```bash
# PostgreSQL backup
pg_dump chess_db > chess_backup_$(date +%Y%m%d).sql

# Restore
psql chess_db < chess_backup_20250815.sql
```

### Application Backup
- Source code in version control
- Configuration files
- Environment variables documentation

## Troubleshooting

### Common Deployment Issues

1. **Port Already in Use**
   ```bash
   # Check what's using port 8080
   sudo netstat -tlnp | grep :8080
   
   # Kill process or change port
   export SERVER_PORT=8081
   ```

2. **Database Connection Issues**
   - Verify database is running
   - Check connection string
   - Verify user permissions

3. **OpenAI API Issues**
   - Verify API key is valid
   - Check API quota and billing
   - Monitor rate limits

### Log Analysis
```bash
# View application logs
tail -f /var/log/chess-app/application.log

# Search for errors
grep ERROR /var/log/chess-app/application.log

# Monitor API calls
grep "OpenAI" /var/log/chess-app/application.log
```

## Performance Tuning

### JVM Options
```bash
java -Xmx512m -Xms256m -XX:+UseG1GC -jar ai-chess-app-1.0.0.jar
```

### Database Optimization
- Add indexes on frequently queried columns
- Monitor slow queries
- Optimize connection pool settings

### Application Optimization
- Enable HTTP compression
- Configure caching headers
- Optimize static resource delivery

## Maintenance

### Regular Tasks
1. **Update Dependencies**
   ```bash
   mvn versions:display-dependency-updates
   mvn versions:use-latest-versions
   ```

2. **Security Updates**
   - Monitor CVE databases
   - Update Spring Boot regularly
   - Scan dependencies for vulnerabilities

3. **Database Maintenance**
   - Regular backups
   - Clean up old games (if needed)
   - Monitor disk usage

### Monitoring Checklist
- [ ] Application health endpoint responding
- [ ] Database connectivity working
- [ ] OpenAI API calls succeeding
- [ ] Disk space sufficient
- [ ] Memory usage normal
- [ ] No error spikes in logs

## Support

For deployment issues:
1. Check application logs
2. Verify environment variables
3. Test database connectivity
4. Validate OpenAI API access
5. Review network configuration

