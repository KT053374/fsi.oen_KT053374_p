mv ${deploy.jars.dir} ${deploy.jars.dir-backup}
mkdir ${deploy.jars.dir}
${deploy.cer_exe}/unzip ${deploy.server.dir}/${deploy.server.ejs} -d ${deploy.jars.dir}
chmod -R 755 ${deploy.jars.dir}
echo 'Install of server_0394 complete!'