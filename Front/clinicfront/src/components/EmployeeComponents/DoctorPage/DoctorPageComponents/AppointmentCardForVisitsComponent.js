import React from "react";
import { Card, CardContent, Typography } from "@material-ui/core";

const AppointmentCard = ({ appointment }) => {
  return (
    <Card style={{ margin: "10px 0" }}>
      <CardContent>
        <Typography variant="h6">
          {appointment.patientFirstName} {appointment.patientSecondName}
        </Typography>
        <Typography color="textSecondary">
          Appointment ID: {appointment.appointmentUUID}
        </Typography>
        <Typography color="textSecondary">
          Date & Time: {appointment.localDateTime}
        </Typography>
        <Typography color="textSecondary">
          Disease: {appointment.disease}
        </Typography>
      </CardContent>
    </Card>
  );
};

export default AppointmentCard;
