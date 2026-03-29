FROM mcr.microsoft.com/mssql/server:2022-latest

COPY --chmod=755 render/sqlserver/init-db.sh /usr/local/bin/init-db.sh

EXPOSE 1433

CMD ["/usr/local/bin/init-db.sh"]
